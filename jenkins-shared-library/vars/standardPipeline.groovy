def call(Map config = [:]) {
    pipeline {
        agent any

        options {
            buildDiscarder(logRotator(numToKeepStr: '5'))
        }

        // 1. Tools Configuration
        tools {
            maven 'Maven-3'
            jdk 'JDK-17'
        }

        // 2. Dynamic Environment Variables
        environment {
            SERVICE_NAME          = "${config.serviceName}"
            APP_PORT              = "${config.appPort}"
            NODE_PORT             = "${config.nodePort}"
            DOCKER_USER           = "${config.dockerUser}"
            IMAGE_NAME            = "${DOCKER_USER}/${SERVICE_NAME}"
            IMAGE_TAG             = "${env.BUILD_NUMBER}"
            K8S_NAMESPACE         = "enterprise-apps"
            DOCKER_CREDENTIALS_ID = "dockerhub-creds"
            KUBECONFIG_CRED_ID    = "k8s-kubeconfig"
            WEBHOOK_CRED_ID       = "discord-webhook-url"
        }

        stages {
            // 3. Stage Clone
            stage('Clone Repository') {
                steps {
                    echo "Cloning repository for ${SERVICE_NAME}..."
                    checkout scm
                }
            }

            // 3.5 Smart Monorepo Change Detection
            stage('Monorepo Change Detection') {
                steps {
                    script {
                        def isManualBuild = currentBuild.getBuildCauses('hudson.model.Cause$UserIdCause').size() > 0
                        def isFirstBuild  = (env.BUILD_NUMBER == '1')

                        def changedFiles = sh(
                            script: "git fetch --deepen=2 >/dev/null 2>&1 || true; git diff --name-only HEAD~1 HEAD || echo 'ALL_CHANGED'",
                            returnStdout: true
                        ).trim()

                        echo "Changed files in latest commit:\n${changedFiles}"

                        if (isManualBuild || isFirstBuild || changedFiles == 'ALL_CHANGED' ||
                            changedFiles.contains("${SERVICE_NAME}/") ||
                            changedFiles.contains("helm-chart/") ||
                            changedFiles.contains("jenkins-shared-library/")) {

                            env.RUN_PIPELINE = "true"
                            echo "Relevant changes detected (or manual trigger). Proceeding with ${SERVICE_NAME} pipeline..."
                        } else {
                            env.RUN_PIPELINE = "false"
                            currentBuild.description = "Skipped (No changes in ${SERVICE_NAME})"
                            echo "No changes detected in ${SERVICE_NAME}/. Skipping remaining stages to save resources."
                        }
                    }
                }
            }

            // 4. Stage Change Config
            stage('Change Config') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    dir("${SERVICE_NAME}") {
                        echo "Setting dynamic port ${APP_PORT} in application.properties..."
                        sh """
                            sed -i 's/server.port=.*/server.port=${APP_PORT}/g' src/main/resources/application.properties
                            sed -i 's/spring.application.name=.*/spring.application.name=${SERVICE_NAME}/g' src/main/resources/application.properties
                            cat src/main/resources/application.properties
                        """
                    }
                }
            }

            // 5. Stage Compile
            stage('Compile Code') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    dir("${SERVICE_NAME}") {
                        echo "Compiling ${SERVICE_NAME} source code..."
                        sh "mvn clean compile"
                    }
                }
            }

            // 6. Stage Test & SonarQube Analysis
            stage('Test & SonarQube Analysis') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    dir("${SERVICE_NAME}") {
                        echo "Running JUnit Tests..."
                        sh "mvn test"

                        echo "Executing SonarQube Code Quality Scan..."
                        withSonarQubeEnv('SonarQube-Server') {
                            sh "mvn sonar:sonar -Dsonar.projectKey=${SERVICE_NAME} -Dsonar.projectName=${SERVICE_NAME}"
                        }
                    }
                }
            }

            // 6.5 Stage Wait for SonarQube Quality Gate
            stage('SonarQube Quality Gate') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    echo "Waiting for SonarQube Quality Gate result via Webhook..."
                    timeout(time: 5, unit: 'MINUTES') {
                        waitForQualityGate abortPipeline: true
                    }
                }
            }

            // 7. Stage Package
            stage('Package Artifact') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    dir("${SERVICE_NAME}") {
                        echo "Packaging ${SERVICE_NAME} JAR file..."
                        sh "mvn package -DskipTests"
                    }
                }
            }

            // 8. Stage Build Dockerfile & Trivy Security Scan + HTML Report
            stage('Build & Scan Docker Image') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    dir("${SERVICE_NAME}") {
                        echo "Building Docker Image ${IMAGE_NAME}:${IMAGE_TAG}..."
                        sh "docker build --build-arg APP_PORT=${APP_PORT} -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest ."

                        echo "Loading Trivy HTML template from Shared Library resources..."
                        writeFile file: 'trivy-html.tpl', text: libraryResource('trivy-html.tpl')

                        echo "Preparing isolated Trivy cache for ${SERVICE_NAME}..."
                        sh """
                            mkdir -p /var/jenkins_home/.trivy-cache-${SERVICE_NAME}
                            if [ -z "\$(ls -A /var/jenkins_home/.trivy-cache-${SERVICE_NAME})" ] && [ -d "/var/jenkins_home/.trivy-cache" ]; then
                                cp -r /var/jenkins_home/.trivy-cache/* /var/jenkins_home/.trivy-cache-${SERVICE_NAME}/ 2>/dev/null || true
                            fi
                            find /var/jenkins_home/.trivy-cache-${SERVICE_NAME} -maxdepth 2 -name "*lock*" -delete 2>/dev/null || true
                        """
                        echo "Generating Trivy HTML & JSON Vulnerability Reports..."
                        sh """
                            trivy image \
                                --timeout 30m \
                                --skip-version-check \
                                --scanners vuln \
                                --cache-dir '/var/jenkins_home/.trivy-cache-${SERVICE_NAME}' \
                                --severity HIGH,CRITICAL \
                                --ignore-unfixed \
                                --ignorefile ../.trivyignore \
                                --format template --template "@trivy-html.tpl" \
                                --output trivy-report.html \
                                ${IMAGE_NAME}:${IMAGE_TAG}

                            trivy image \
                                --timeout 30m \
                                --skip-version-check \
                                --scanners vuln \
                                --cache-dir '/var/jenkins_home/.trivy-cache-${SERVICE_NAME}' \
                                --severity HIGH,CRITICAL \
                                --ignore-unfixed \
                                --ignorefile ../.trivyignore \
                                --format json \
                                --output trivy-report.json \
                                ${IMAGE_NAME}:${IMAGE_TAG}
                        """

                        archiveArtifacts artifacts: 'trivy-report.html, trivy-report.json', allowEmptyArchive: true

                        publishHTML(target: [
                            allowMissing: false,
                            alwaysLinkToLastBuild: true,
                            keepAll: true,
                            reportDir: '.',
                            reportFiles: 'trivy-report.html',
                            reportName: 'Trivy Security Report'
                        ])

                        echo "Enforcing Security Gate on CRITICAL vulnerabilities (Blocking Mode)..."
                        sh """
                            trivy image \
                                --timeout 30m \
                                --skip-version-check \
                                --scanners vuln \
                                --cache-dir '/var/jenkins_home/.trivy-cache-${SERVICE_NAME}' \
                                --severity CRITICAL \
                                --ignore-unfixed \
                                --ignorefile ../.trivyignore \
                                --exit-code 1 \
                                ${IMAGE_NAME}:${IMAGE_TAG} | tee trivy-critical.log
                            if grep -qE "CRITICAL: [1-9]" trivy-critical.log; then
                                echo "SECURITY GATE FAILED: Critical vulnerabilities detected!"
                                exit 1
                            fi
                        """
                    }
                }
            }

            // 9. Stage Push Docker Image
            stage('Push Docker Image') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    echo "Pushing ${IMAGE_NAME}:${IMAGE_TAG} to Docker Hub..."
                    withCredentials([usernamePassword(credentialsId: "${DOCKER_CREDENTIALS_ID}", usernameVariable: 'DOCKER_USERNAME', passwordVariable: 'DOCKER_PASSWORD')]) {
                        retry(3) {
                            sh """
                                echo "\$DOCKER_PASSWORD" | docker login -u "\$DOCKER_USERNAME" --password-stdin
                                docker push ${IMAGE_NAME}:${IMAGE_TAG}
                                docker push ${IMAGE_NAME}:latest
                                docker logout
                            """
                        }
                    }
                }
            }

            // 10. Stage Deploy to Kubeadm Cluster via Helm
            stage('Helm Deploy to Kubeadm') {
                when {
                    expression { env.RUN_PIPELINE == 'true' }
                }
                steps {
                    echo "Deploying ${SERVICE_NAME} to Kubeadm Cluster using Helm..."
                    withCredentials([file(credentialsId: "${KUBECONFIG_CRED_ID}", variable: 'KUBECONFIG_FILE')]) {
                        sh """
                            export KUBECONFIG="\$KUBECONFIG_FILE"
                            helm upgrade --install ${SERVICE_NAME} ./helm-chart \
                                --namespace ${K8S_NAMESPACE} --create-namespace \
                                --set serviceName=${SERVICE_NAME} \
                                --set image.repository=${IMAGE_NAME} \
                                --set image.tag=${IMAGE_TAG} \
                                --set service.port=${APP_PORT} \
                                --set service.nodePort=${NODE_PORT} \
                                --set image.pullPolicy=Always \
                                --wait --timeout=600s
                            kubectl get pods,svc -n ${K8S_NAMESPACE} -l app=${SERVICE_NAME}
                        """
                    }
                }
            }
        }

        post {
            success {
                script {
                    if (env.RUN_PIPELINE == 'true') {
                        withCredentials([string(credentialsId: "${WEBHOOK_CRED_ID}", variable: 'WEBHOOK_URL')]) {
                            sh """
                                curl -H "Content-Type: application/json" -X POST -d '{
                                    "content": "✅ **CI/CD Pipeline Succeeded!**\\n**Service:** `${SERVICE_NAME}`\\n**Build:** `#${IMAGE_TAG}`\\n**Security Gates:** `SonarQube & Trivy PASSED`\\n**App Port:** `${APP_PORT}` (NodePort: `${NODE_PORT}`)\\n**Image:** `${IMAGE_NAME}:${IMAGE_TAG}`"
                                }' "\$WEBHOOK_URL"
                            """
                        }
                    }
                }
            }
            failure {
                withCredentials([string(credentialsId: "${WEBHOOK_CRED_ID}", variable: 'WEBHOOK_URL')]) {
                    sh """
                        curl -H "Content-Type: application/json" -X POST -d '{
                            "content": "❌ **CI/CD Pipeline Blocked/Failed!**\\n**Service:** `${SERVICE_NAME}`\\n**Build:** `#${IMAGE_TAG}`\\nCheck SonarQube Quality Gate or Trivy Security Report in Jenkins."
                        }' "\$WEBHOOK_URL"
                    """
                }
            }
            always {
                echo "Executing Post-Build Workspace & Docker Image Cleanup..."
                sh """
                    docker rmi -f ${IMAGE_NAME}:${IMAGE_TAG} ${IMAGE_NAME}:latest 2>/dev/null || true
                    docker image prune -f || true
                """
                cleanWs()
            }
        }
    }
}

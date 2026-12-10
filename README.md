<div align="center">
  <h1>🚀 Enterprise DevSecOps CI/CD & Observability Platform</h1>
  <p><b>Centralized Jenkins Shared Library • Unified Helm Packaging • Multi-Node Kubeadm • Full-Stack Prometheus & Grafana</b></p>
  <p>
    <img src="https://img.shields.io/badge/Jenkins-Shared_Library-D24939?style=for-the-badge&logo=jenkins&logoColor=white" alt="Jenkins Shared Library" />
    <img src="https://img.shields.io/badge/Kubernetes-Kubeadm_Cluster-326CE5?style=for-the-badge&logo=kubernetes&logoColor=white" alt="Kubernetes Kubeadm" />
    <img src="https://img.shields.io/badge/Helm-Unified_Chart-0F1689?style=for-the-badge&logo=helm&logoColor=white" alt="Helm" />
    <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
    <img src="https://img.shields.io/badge/Spring_Boot-Java_17-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot Java 17" />
    <br>
    <img src="https://img.shields.io/badge/SonarQube-Quality_Gate-4E9BCD?style=for-the-badge&logo=sonarqube&logoColor=white" alt="SonarQube" />
    <img src="https://img.shields.io/badge/Aqua_Trivy-CVE_Scanner-1904DA?style=for-the-badge&logo=aquasecurity&logoColor=white" alt="Trivy" />
    <img src="https://img.shields.io/badge/Prometheus-Metrics_&_Alerts-E6522C?style=for-the-badge&logo=prometheus&logoColor=white" alt="Prometheus" />
    <img src="https://img.shields.io/badge/Grafana-Observability-F46800?style=for-the-badge&logo=grafana&logoColor=white" alt="Grafana" />
    <img src="https://img.shields.io/badge/Discord-ChatOps_Alerts-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord ChatOps" />
    <img src="https://img.shields.io/badge/DevSecOps-Production_Ready-4CAF50?style=for-the-badge" alt="Production Ready" />
  </p>
</div>

<br>

---

<details>
  <summary><b>📑 Table of Contents</b> (Click to expand)</summary>
  <ol>
    <li><a href="#-1-project-overview">Project Overview</a></li>
    <li><a href="#-2-architecture-diagram">Architecture Diagram</a></li>
    <li><a href="#-3-pipeline-anatomy--dry-microservice-onboarding">Pipeline Anatomy & DRY Microservice Onboarding</a></li>
    <li><a href="#-4-devsecops--security-governance">DevSecOps & Security Governance</a></li>
    <li><a href="#-5-technology-stack">Technology Stack</a></li>
    <li><a href="#-6-repository-structure">Repository Structure</a></li>
    <li><a href="#-7-prerequisites">Prerequisites</a></li>
    <li><a href="#-8-execution--deployment-guide">Execution & Deployment Guide</a></li>
    <li><a href="#-9-implementation-stages--verification-visual-evidence">Implementation Stages & Verification (Visual Evidence)</a></li>
    <li><a href="#-10-troubleshooting--engineering-challenges-solved">Troubleshooting & Engineering Challenges Solved</a></li>
    <li><a href="#-11-future-enhancements">Future Enhancements</a></li>
    <li><a href="#-12-contact--connect">Contact & Connect</a></li>
    <li><a href="#-13-license">License</a></li>
  </ol>
</details>


## 📖 1. Project Overview

**Enterprise DevSecOps CI/CD & Observability Platform** is a production-grade, **DRY (Don't Repeat Yourself)** internal developer platform engineered to automate the end-to-end build, security scanning, packaging, deployment, and real-time monitoring of multi-service Java Spring Boot workloads on a **multi-node Kubernetes (`kubeadm`) cluster**.

In traditional microservice architectures, maintaining separate, monolithic `Jenkinsfile` scripts and hardcoded Kubernetes YAML manifests per service leads to severe code duplication and configuration drift. This platform solves that challenge by decoupling pipeline logic from application repositories: a single centralized **Jenkins Shared Library (`standardPipeline.groovy`)** and a unified **Helm Chart (`helm-chart/`)** dynamically orchestrate three distinct microservices (`service-a`, `service-b`, and `service-c`) using lightweight **7-line `Jenkinsfile` callers**.

### 🌟 Key Engineering Highlights

* **Centralized 10-Stage Jenkins Shared Library:** Encapsulates the entire CI/CD lifecycle inside `vars/standardPipeline.groovy`, dynamically injecting runtime ports (`8081`, `8082`, `8083`), service names, and build tags per microservice.
* **Smart Monorepo Change Detection (`git diff` Filtering):** Inspects commit diffs (`git diff --name-only HEAD~1 HEAD`) on GitHub Webhook triggers. Only modified microservices (or all services when shared `helm-chart/` or `jenkins-shared-library/` files change) execute the full pipeline, while untouched services gracefully skip remaining stages to conserve compute resources.
* **Enforced Shift-Left DevSecOps Gates:**
  * **SAST & Quality Gate:** Runs JUnit tests and **SonarQube** static code analysis, pausing execution via `waitForQualityGate abortPipeline: true` (backed by an internal Docker network webhook) to block builds failing code quality standards.
  * **Container CVE Scanning & HTML Reporting:** Renders interactive vulnerability dashboards inside Jenkins using `libraryResource('trivy-html.tpl')` and the **HTML Publisher** plugin, executing a dual-pass **Aqua Trivy** scan (`HIGH` audit mode + `CRITICAL` blocking mode with `--exit-code 1` and centralized `.trivyignore` expiration rules).
* **Unified Helm Packaging on Multi-Node `kubeadm`:** Replaces repetitive Kubernetes manifests with a single parameterized Helm chart deployed into the isolated `enterprise-apps` namespace across `k8s-master-01`, `k8s-worker-01`, and `k8s-worker-02`, utilizing ephemeral `Secret file` `kubeconfig` credentials and automated post-build Docker/workspace cleanup.
* **Zero-Touch Webhooks & ChatOps Alerting:** Integrates **GitHub Webhooks** (tunneled via `ngrok`) for automated push-triggered builds and **Discord Webhooks** for real-time build status notifications.
* **Full-Stack Observability & Proactive Incident Response:** Instruments all microservices with **Spring Boot Actuator** and **Micrometer**, scraped automatically by **Prometheus Operator (`ServiceMonitor`)**, visualized in **Grafana**, and governed by custom **`PrometheusRule`** SLAs (`MicroserviceDown` & `HighJvmHeapMemory`) routed through **Alertmanager** to Discord (`[FIRING]` & `[RESOLVED]`).

### 🌐 Platform & Microservices Topology Matrix

| Component / Service | Namespace / Runtime | Internal Port | External Access (`NodePort` / Host) | Purpose & Role |
| :--- | :--- | :---: | :---: | :--- |
| **`service-a`** | `enterprise-apps` (K8s) | `8081` | `NodePort 30081` | Spring Boot Microservice A + Actuator Metrics |
| **`service-b`** | `enterprise-apps` (K8s) | `8082` | `NodePort 30082` | Spring Boot Microservice B + Actuator Metrics |
| **`service-c`** | `enterprise-apps` (K8s) | `8083` | `NodePort 30083` | Spring Boot Microservice C + Actuator Metrics |
| **Jenkins CI Server** | Docker (`cicd-net`) | `8080` | `Host :8080` (`ngrok` Webhook) | Custom LTS Image (Docker, Trivy, Kubectl, Helm 3) |
| **SonarQube Server** | Docker (`cicd-net`) | `9000` | `Host :9000` | SAST Code Quality & Webhook Quality Gate |
| **Prometheus** | `monitoring` (K8s) | `9090` | `NodePort 30090` | Time-Series Metrics Scraping & Rule Evaluation |
| **Grafana** | `monitoring` (K8s) | `3000` | `NodePort 30300` | JVM Memory, CPU & HTTP Traffic Dashboards |
| **Alertmanager** | `monitoring` (K8s) | `9093` | `NodePort 30093` | Incident Deduplication & Discord Alert Routing |

## 🏛️ 2. Architecture Diagram

The following interactive architecture diagram illustrates the complete end-to-end control flow, spanning **Ansible & Terraform Provisioning**, **Shift-Left DevSecOps CI**, **AWS Cloud Services**, **ArgoCD GitOps**, **Zero-Trust Security Governance**, **Polyglot Microservices**, and **Full-Stack Observability**:

<p align="center">
  <img src="docs/project-diagram.png" width="100%">
  <br>
  <em><b>Figure 1:</b> System Architecture Diagram </em>
</p>

🧩 Architectural Planes Breakdown
Event-Driven CI & Smart Filtering Plane: Code commits pushed to the GitHub Monorepo trigger webhooks through an ngrok tunnel into Jenkins. The Shared Library evaluates git diff paths so only modified services execute full builds, followed by automatic post-build workspace and local Docker image pruning (cleanWs() & docker rmi).

Shift-Left DevSecOps Gate Plane: Every build passes two mandatory security checkpoints before registry publication: SonarQube static code analysis (enforced via internal Docker network webhook waitForQualityGate) and Aqua Trivy vulnerability scanning (generating an HTML report in Jenkins while blocking CRITICAL CVEs via --exit-code 1).

Parameterized Helm Delivery Plane: Rather than maintaining per-service Kubernetes manifests, Jenkins injects dynamic values (serviceName, appPort, nodePort, image.tag) into a single helm-chart/ and deploys into the enterprise-apps namespace on kubeadm using encrypted Secret file credentials.

Observability & Self-Healing Alert Plane: Microservices expose Micrometer/Actuator telemetry scraped automatically via ServiceMonitor resources into Prometheus, visualized in Grafana, and evaluated against PrometheusRule thresholds (MicroserviceDown, HighJvmHeapMemory) routed through Alertmanager to Discord.

## ⚙️ 3. Pipeline Anatomy & DRY Microservice Onboarding

To onboard a new microservice (e.g., `service-d`), developers only need to create a **7-line `Jenkinsfile`**—inheriting the entire 10-stage CI/CD, security scanning, Helm deployment, and ChatOps workflow automatically:

```groovy
@Library('enterprise-shared-library') _

standardPipeline(
    serviceName: 'service-a',
    appPort: '8081',
    nodePort: '30081',
    dockerUser: 'your-dockerhub-username'
)
```
🔄 Centralized Shared Library Execution Stages (standardPipeline.groovy)

Stage,Name,Tooling / Mechanism,Gate / Failure Behavior
1 & 2,Tools & Dynamic Environment,"JDK-17, Maven-3, Groovy Map config","Binds SERVICE_NAME, APP_PORT, NODE_PORT, and IMAGE_TAG (BUILD_NUMBER)."
3,Clone Repository,Git SCM (checkout scm),Pulls latest commit from main.
3.5,Monorepo Change Detection,git diff --name-only HEAD~1 HEAD,Smart Skip: Bypasses remaining stages if changes do not affect the target service or shared charts/libraries.
4,Dynamic Config Injection,GNU sed,Replaces server.port and spring.application.name inside application.properties at runtime.
5,Compile Code,mvn clean compile,Fails fast on syntax or dependency resolution errors.
6,Test & SAST Analysis,JUnit 5 + mvn sonar:sonar,Executes unit tests and uploads static analysis metrics to SonarQube.
6.5,SonarQube Quality Gate,waitForQualityGate (Webhook),Blocking Gate (abortPipeline: true): Halts pipeline if code quality thresholds fail.
7,Package Artifact,mvn package -DskipTests,Produces executable target/app.jar.
8,Docker Build & Trivy Scan,Docker CLI + Aqua Trivy + HTML Publisher,"Generates interactive HTML report (libraryResource), audits HIGH, and blocks (--exit-code 1) on unignored CRITICAL CVEs."
9,Push Docker Image,Docker Hub (withCredentials),Authenticates securely via --password-stdin and pushes :${BUILD_NUMBER} & :latest.
10,Helm Deploy to Kubeadm,Helm 3 (helm upgrade --install),Uses ephemeral Secret file kubeconfig to deploy into enterprise-apps namespace with --wait.
Post,ChatOps & Cleanup,Discord Webhook + docker rmi + cleanWs(),Sends ✅ / ❌ build alerts to Discord and prunes local Docker images & workspaces.

🛡️ 4. DevSecOps & Security Governance

Security controls are embedded across every layer of the delivery pipeline and Kubernetes runtime:

    Zero Hardcoded Credentials: All registry tokens, SonarQube keys, and Discord webhooks are stored encrypted in the Jenkins Credentials Store and injected strictly at runtime via withCredentials.

    Ephemeral kubeconfig Mounting: Cluster admin credentials (k8s-kubeconfig) are mounted as temporary Secret file variables exclusively during Stage 10 (Helm Deploy) and automatically purged afterward.

    Shift-Left SAST Enforcement: SonarQube blocks unverified code from ever being packaged into a container artifact via synchronous webhook Quality Gates.

    Dual-Pass Container Scanning & CVE TTLs: Trivy enforces zero unfixed-free CRITICAL vulnerabilities (--exit-code 1) while managing approved exceptions in .trivyignore with mandatory expiration dates (exp:YYYY-MM-DD).

    Minimalist Container Footprint: Microservices run on eclipse-temurin:17-jre-alpine, minimizing OS package attack surfaces.

    Namespace Isolation & Secret Sanitization: Application workloads (enterprise-apps) are isolated from observability infrastructure (monitoring), and all live webhook URLs are sanitized before Git commits.

## 📂 5. Repository Structure

The repository follows a clean, enterprise-grade **Monorepo** architecture that strictly separates centralized CI/CD pipeline logic, parameterized Helm templates, host infrastructure provisioning, and individual Spring Boot microservices:

```text
enterprise-devsecops-cicd-k8s/
├── docs/                                         # 20 End-to-End Verification & Execution Screenshots
├── infrastructure/                               # Host & Observability Stack Provisioning
│   ├── setup-host.sh                             # Automated setup (Docker, Compose, Helm 3, Ngrok, sysctl)
│   ├── Dockerfile.jenkins                        # Custom Jenkins LTS image (Docker CLI, Trivy, Kubectl, Helm 3)
│   ├── docker-compose.yml                        # Orchestrates Jenkins & SonarQube on cicd-net bridge
│   └── monitoring-values.yaml                    # kube-prometheus-stack values (NodePorts, Probes & Discord Alertmanager)
├── helm-chart/                                   # Unified Parameterized Helm Chart for All Microservices
│   ├── Chart.yaml                                # Helm chart metadata (apiVersion: v2)
│   ├── values.yaml                               # Default template values (replicaCount: 1, NodePort overrides)
│   └── templates/
│       ├── deployment.yaml                       # Dynamic Deployment with Actuator Liveness/Readiness probes & resource limits
│       ├── service.yaml                          # Dynamic NodePort Service with Prometheus scrape labels
│       ├── servicemonitor.yaml                   # Prometheus Operator ServiceMonitor (15s scrape interval)
│       └── prometheusrule.yaml                   # Proactive SLA Alert Rules (MicroserviceDown & HighJvmHeapMemory)
├── jenkins-shared-library/                       # Centralized DRY Jenkins Shared Library
│   ├── vars/
│   │   └── standardPipeline.groovy               # 10-Stage Groovy Pipeline (git-diff filter, SonarQube Gate, Trivy, Helm, ChatOps)
│   ├── resources/
│   │   └── trivy-html.tpl                        # Go-template for rendering interactive Trivy HTML reports in Jenkins
│   └── src/                                      # Standard Groovy source directory structure
├── service-a/                                    # Microservice A (App Port: 8081 | NodePort: 30081)
│   ├── src/
│   │   ├── main/java/com/enterprise/app/
│   │   │   └── Application.java                  # Spring Boot REST controller exposing dynamic service & port metadata
│   │   ├── main/resources/
│   │   │   └── application.properties            # Dynamic port placeholder & Actuator/Prometheus metrics configuration
│   │   └── test/java/com/enterprise/app/
│   │       └── ApplicationTests.java             # JUnit 5 context verification tests
│   ├── Dockerfile                                # Lightweight eclipse-temurin:17-jre-alpine image with dynamic APP_PORT
│   ├── pom.xml                                   # Maven build with Spring Boot Web, Actuator, Micrometer & SonarQube plugins
│   └── Jenkinsfile                               # 7-line caller invoking standardPipeline(serviceName: 'service-a', appPort: '8081')
├── service-b/                                    # Microservice B (App Port: 8082 | NodePort: 30082)
│   └── ...                                       # Identical structure parameterized via Jenkinsfile (appPort: '8082')
├── service-c/                                    # Microservice C (App Port: 8083 | NodePort: 30083)
│   └── ...                                       # Identical structure parameterized via Jenkinsfile (appPort: '8083')
├── .trivyignore                                  # Centralized CVE ignore list with expiration dates (exp:YYYY-MM-DD)
├── .gitignore                                    # Excludes build artifacts (target/, *.jar) and sensitive kubeconfig files
└── README.md                                     # Comprehensive Enterprise Architecture & Deployment Guide
```

## 📋 6. Prerequisites

Before deploying the CI/CD infrastructure, microservices, and observability stack, ensure your environment meets the following hardware, cluster, and account requirements:

### 🖥️ Infrastructure & Cluster Requirements
* **Multi-Node Kubernetes (`kubeadm`) Cluster:** A running Kubernetes cluster (`k8s-master-01`, `k8s-worker-01`, `k8s-worker-02`) using `containerd` as the container runtime, a configured Pod network CNI, and Linux swap permanently disabled across all nodes (`swapoff -a` and commented out in `/etc/fstab`).
* **Host Compute Capacity:** Ubuntu Linux (`22.04` / `24.04` LTS) with at least **8 GiB RAM** and **30+ GB free disk space** if co-hosting Jenkins, SonarQube, and the Kubernetes control plane.
* **Kernel Memory Parameter:** `vm.max_map_count=262144` configured on the host running SonarQube (automated by `infrastructure/setup-host.sh`).

### 🛠️ Required CLI Tools & Runtimes
* [Git](https://git-scm.com/downloads) — Version control for pushing changes and triggering Monorepo webhooks.
* [Docker Engine](https://docs.docker.com/engine/install/) & [Docker Compose](https://docs.docker.com/compose/install/) — Runs the custom Jenkins LTS and SonarQube Community containers on the `cicd-net` bridge network.
* [`kubectl` CLI](https://kubernetes.io/docs/tasks/tools/) — Configured with a cluster-admin `kubeconfig` targeting the `kubeadm` API server's reachable node IP (not `127.0.0.1`).
* [Helm 3 CLI](https://helm.sh/docs/intro/install/) — Used for deploying `kube-prometheus-stack` and executing parameterized microservice releases.
* [Ngrok Agent](https://ngrok.com/download) — Exposes local Jenkins (`:8080`) over a public HTTPS tunnel to receive GitHub Webhooks.

### 🔑 External Accounts & Credentials
* **GitHub Account:** To host the Monorepo and configure `POST /github-webhook/` push triggers.
* **Docker Hub Account & Access Token:** Required to store versioned (`:${BUILD_NUMBER}`) and `:latest` microservice images (`dockerhub-creds`).
* **Ngrok Authtoken:** Free account token to authenticate the local HTTP tunnel.
* **Discord Channel Webhook URL:** Required for real-time CI/CD build notifications and Alertmanager SLA incident alerts (`discord-webhook-url`).

## 🚀 7. Execution & Deployment Guide

This guide walks through provisioning the CI/CD host, deploying the observability stack on `kubeadm`, configuring Jenkins and SonarQube, enabling automated webhooks, and validating end-to-end delivery and incident alerting.

---

### ⚙️ 7.1 Host Provisioning & CI/CD Stack Deployment

**1. Clone the repository and run the automated host provisioning script:**
```bash
git clone [https://github.com/YOUR_GITHUB_USERNAME/enterprise-devsecops-cicd-k8s.git](https://github.com/YOUR_GITHUB_USERNAME/enterprise-devsecops-cicd-k8s.git)
cd enterprise-devsecops-cicd-k8s/infrastructure

chmod +x setup-host.sh
./setup-host.sh
```
(This installs Docker Engine, Docker Compose, Helm 3, and Ngrok, while setting vm.max_map_count=262144 for SonarQube's Elasticsearch engine.)

2. Build and launch the custom Jenkins & SonarQube containers:
```bash
sudo docker-compose up -d --build
```
(Builds Dockerfile.jenkins containing Docker CLI, Aqua Trivy, kubectl, and Helm 3, and connects both containers on the internal cicd-net bridge network.)

3. Verify container status and multi-node kubeadm cluster readiness:
```bash
sudo docker ps
kubectl get nodes -o wide
```

📊 7.2 Deploying the Observability & Alerting Stack (kubeadm)
Deploy kube-prometheus-stack into the monitoring namespace with custom NodePort mappings (30090 Prometheus, 30300 Grafana, 30093 Alertmanager), tuned Grafana liveness probes (initialDelaySeconds: 300), and namespace-scoped Discord alert routing:
```bash
# 1. Inject your Discord Webhook URL into infrastructure/monitoring-values.yaml (do not commit raw secrets)
sed -i 's|YOUR_DISCORD_WEBHOOK_URL|<YOUR_ACTUAL_DISCORD_WEBHOOK_URL>|g' monitoring-values.yaml

# 2. Add Prometheus Community Helm repository and install the stack
helm repo add prometheus-community [https://prometheus-community.github.io/helm-charts](https://prometheus-community.github.io/helm-charts)
helm repo update

helm upgrade --install monitoring prometheus-community/kube-prometheus-stack \
  --namespace monitoring --create-namespace \
  -f monitoring-values.yaml \
  --wait --timeout=600s

# 3. Revert secret placeholder in Git working tree and verify monitoring pods
git checkout -- monitoring-values.yaml
kubectl get pods,svc -n monitoring
```

🔐 7.3 SonarQube & Jenkins Configuration
A. SonarQube Setup (http://<VM-IP>:9000)
Log in with default credentials (admin / admin) and update the admin password.

Navigate to My Account -> Security -> Generate Tokens, create a Global Analysis Token named jenkins-token, and copy it.

Navigate to Administration -> Configuration -> Webhooks -> Create:

Name: jenkins-webhook

URL: http://jenkins:8080/sonarqube-webhook/ (uses internal cicd-net DNS)

B. Jenkins Setup (http://<VM-IP>:8080)
1. Retrieve the initial administrator password and complete plugin installation:
```bash
sudo docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```
2. Navigate to Manage Jenkins -> Plugins -> Available plugins and install:

SonarQube Scanner

Docker Pipeline

Pipeline: Stage View

HTML Publisher

3. Enable CSS rendering for Trivy HTML reports under Manage Jenkins -> Script Console:
```Groovy
System.setProperty("hudson.model.DirectoryBrowserSupport.CSP", "")
```

4. Prepare a reachable kubeconfig file for Jenkins (ensuring server: points to k8s-master-01's IP):
```bash
cp ~/.kube/config ~/kubeconfig-jenkins
```

5. Add 4 Global Credentials under Manage Jenkins -> Credentials -> System -> Global credentials:
Credential ID,Kind,Value / File
dockerhub-creds,Username with password,Docker Hub Username & Access Token
sonarqube-token,Secret text,Generated SonarQube Global Analysis Token
k8s-kubeconfig,Secret file,Upload ~/kubeconfig-jenkins (delete local copy afterward)
discord-webhook-url,Secret text,Discord Channel Webhook URL

6. Configure Build Tools under Manage Jenkins -> Tools:

JDK installations: Name: JDK-17 | Uncheck Install automatically | JAVA_HOME: /opt/java/openjdk

Maven installations: Name: Maven-3 | Check Install automatically (Latest 3.9.x)

7. Configure System & Shared Library under Manage Jenkins -> System:

SonarQube servers: Name: SonarQube-Server | Server URL: http://sonarqube:9000 | Token: sonarqube-token

Global Trusted Pipeline Libraries:

Name: enterprise-shared-library

Default version: main

Retrieval method: Modern SCM -> Git -> Repository URL: https://github.com/YOUR_GITHUB_USERNAME/enterprise-devsecops-cicd-k8s.git

Advanced -> Library Path: jenkins-shared-library


🔗 7.4 GitHub Webhooks & Multi-Service Pipeline Jobs
1. Expose local Jenkins via Ngrok and register the GitHub Webhook:
```bash
ngrok config add-authtoken <YOUR_NGROK_TOKEN>
nohup ngrok http 8080 > ~/ngrok.log 2>&1 &
sleep 3
curl -s http://localhost:4040/api/tunnels | grep -o 'https://[^"]*ngrok-free.app'
```
In your GitHub repository, navigate to Settings -> Webhooks -> Add webhook:

Payload URL: https://<YOUR-NGROK-SUBDOMAIN>.ngrok-free.app/github-webhook/

Content type: application/json | Trigger: Just the push event

2. Create the 3 Jenkins Pipeline Jobs:
Create three Pipeline items (service-a-pipeline, service-b-pipeline, and service-c-pipeline). For each job:

Enable GitHub hook trigger for GITScm polling under Build Triggers.

Select Pipeline script from SCM -> Git -> Branch */main.

Set Script Path to service-a/Jenkinsfile, service-b/Jenkinsfile, and service-c/Jenkinsfile respectively.

✅ 7.5 End-to-End Verification, Load Generation & Chaos Testing
1. Verify Helm releases, Kubernetes resources, and dynamic service ports:
```bash
helm list -n enterprise-apps
kubectl get deployments,pods,svc,servicemonitors,prometheusrules -n enterprise-apps -o wide

NODE_IP=$(kubectl get nodes -o jsonpath='{.items[0].status.addresses[?(@.type=="InternalIP")].address}')
curl -s http://$NODE_IP:30081 && echo ""
curl -s http://$NODE_IP:30082 && echo ""
curl -s http://$NODE_IP:30083 && echo ""
```

2. Generate HTTP traffic and visualize metrics in Grafana:
```Bash
for i in {1..100}; do
  curl -s http://$NODE_IP:30081/ > /dev/null
  curl -s http://$NODE_IP:30082/ > /dev/null
  curl -s http://$NODE_IP:30083/ > /dev/null
done
```
Open Grafana at http://<NODE-IP>:30300 (admin / admin), navigate to Dashboards -> New -> Import, and import dashboard ID 4701 (Spring Boot Micrometer) to inspect live JVM Heap Memory, CPU, and HTTP request rates per service.

3. Simulate an outage to validate PrometheusRule & Discord Alertmanager ChatOps:
```Bash
# Scale service-a to 0 to trigger MicroserviceDown ([FIRING] alert after 1m)
kubectl scale deployment service-a-deployment -n enterprise-apps --replicas=0

# Restore replica count to trigger automatic recovery ([RESOLVED] alert)
kubectl scale deployment service-a-deployment -n enterprise-apps --replicas=1
```

🧹 7.6 Environment Teardown & Resource Cleanup
To cleanly tear down workloads and reclaim cluster storage:
```bash
helm uninstall service-a service-b service-c -n enterprise-apps
helm uninstall monitoring -n monitoring
kubectl delete namespace enterprise-apps monitoring

cd ~/enterprise-devsecops-cicd-k8s/infrastructure
sudo docker-compose down -v
sudo docker system prune -af --volumes
```

## 📸 8. Implementation Stages & Verification (Visual Evidence)

This section presents visual proof of every engineering phase across the platform—validating cluster readiness, zero-trust secret management, dynamic Shared Library execution, enforced DevSecOps security gates, smart Monorepo path filtering, full-stack Prometheus/Grafana telemetry, and automated ChatOps incident response.

---

### 🏗️ Phase 1: Multi-Node Kubeadm Cluster & CI/CD Stack Initialization
*Provisioning the custom Jenkins LTS container (with Docker CLI, Trivy, `kubectl`, and Helm 3) alongside SonarQube on `cicd-net`, and verifying multi-node `kubeadm` cluster readiness.*

<p align="center">
  <img src="docs/01-kubeadm-and-containers.png" width="90%">
  <br>
  <em><b>Figure 2:</b> Multi-node <code>kubeadm</code> cluster (<code>k8s-master-01</code>, <code>k8s-worker-01</code>, <code>k8s-worker-02</code>) in <code>Ready</code> state alongside active Jenkins and SonarQube containers.</em>
</p>

<hr>

### 🔐 Phase 2: Jenkins Governance, Shared Library & Webhook Automation
*Eliminating hardcoded credentials via Jenkins Credentials Store, linking the centralized Groovy Shared Library, and automating push triggers with GitHub Webhooks.*

<p align="center">
  <img src="docs/02-jenkins-credentials.png" width="90%">
  <br>
  <em><b>Figure 3:</b> Ephemeral <code>Secret file</code> kubeconfig and token credentials configured in Jenkins Credentials Store.</em>
</p>

<p align="center">
  <img src="docs/03-shared-library-setup-part1.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/03-shared-library-setup-part2.png" width="48%">
  <br>
  <em><b>Figure 4 & 5:</b> Global Trusted Pipeline Library configuration (Part 1: Library Name & Default Version | Part 2: Git SCM & <code>jenkins-shared-library</code> Path).</em>
</p>

<p align="center">
  <img src="docs/04-github-webhook-green.png" width="90%">
  <br>
  <em><b>Figure 6:</b> GitHub Webhook successfully delivering push events to Jenkins over the secure Ngrok tunnel.</em>
</p>

### ⚙️ Phase 3: Centralized 10-Stage CI/CD Execution & Helm Delivery
*Executing the parameterized Groovy template across all three Spring Boot microservices, pushing versioned images to Docker Hub, deploying via Helm to `kubeadm`, and sending ChatOps build alerts.*

<p align="center">
  <img src="docs/05-pipeline-stages-view.png" width="90%">
  <br>
  <em><b>Figure 6:</b> End-to-end 10-stage Jenkins Pipeline execution in Stage View completing dynamic port injection, security scans, and Helm deployment.</em>
</p>

<p align="center">
  <img src="docs/08-discord-notifications.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/09-helm-and-kubeadm-status.png" width="48%">
  <br>
  <em><b>Figure 7 & 8:</b> Real-time Discord CI/CD build notifications (left), and Helm releases with <code>curl</code> verification across dynamic NodePorts <code>30081</code>, <code>30082</code>, and <code>30083</code> (right).</em>
</p>

<hr>

### 🛡️ Phase 4: Shift-Left DevSecOps Gates (SonarQube & Aqua Trivy)
*Enforcing code quality gates via internal SonarQube webhooks and scanning container images with Aqua Trivy—generating interactive HTML reports and blocking `CRITICAL` CVEs.*

<p align="center">
  <img src="docs/06-sonarqube-analysis.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/10-sonarqube-webhook-config.png" width="48%">
  <br>
  <em><b>Figure 9 & 10:</b> All three microservices passing SonarQube static analysis (left), and internal Docker network webhook configured to notify Jenkins at <code>http://jenkins:8080/sonarqube-webhook/</code> (right).</em>
</p>

<p align="center">
  <img src="docs/11-quality-gate-enforcement.png" width="90%">
  <br>
  <em><b>Figure 11:</b> Enforced <code>waitForQualityGate</code> halting a failing build prior to packaging, followed by a green recovery run once code quality thresholds are met.</em>
</p>

<p align="center">
  <img src="docs/07-trivy-security-scan.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/12-trivy-gate-blocked.png" width="48%">
  <br>
  <em><b>Figure 12 & 13:</b> Trivy CLI vulnerability audit table in console logs (left), and automated pipeline termination (<code>--exit-code 1</code>) when a <code>CRITICAL</code> CVE is detected (right).</em>
</p>

<p align="center">
  <img src="docs/13-trivy-html-dashboard.png" width="90%">
  <br>
  <em><b>Figure 14:</b> Interactive Trivy HTML Security Report dynamically generated via Shared Library <code>libraryResource('trivy-html.tpl')</code> and published inside Jenkins.</em>
</p>

<hr>

### ⚡ Phase 5: Smart Monorepo Optimization & Automated Resource Cleanup
*Conserving CI/CD compute and host disk space via `git diff` path filtering and post-build Docker/workspace pruning.*

<p align="center">
  <img src="docs/14-monorepo-smart-skip.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/15-post-build-cleanup.png" width="48%">
  <br>
  <em><b>Figure 15 & 16:</b> Smart Monorepo path detection automatically skipping untouched microservices (left), and <code>post { always }</code> pruning local Docker images and cleaning workspaces (right).</em>
</p>

<hr>

### 📊 Phase 6: Full-Stack Observability & Proactive Discord Alerting
*Scraping Spring Boot Actuator/Micrometer metrics via Prometheus Operator `ServiceMonitors`, visualizing live JVM/HTTP telemetry in Grafana, and routing `PrometheusRule` SLAs through Alertmanager to Discord.*

<p align="center">
  <img src="docs/16-monitoring-stack-pods.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/17-prometheus-targets-up.png" width="48%">
  <br>
  <em><b>Figure 18 & 19:</b> <code>kube-prometheus-stack</code> pods running in the <code>monitoring</code> namespace (left), and Prometheus automatically discovering all three microservice <code>ServiceMonitors</code> in <code>UP</code> state (right).</em>
</p>

<p align="center">
  <img src="docs/18-grafana-springboot-dashboard-part1.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/18-grafana-springboot-dashboard-part2.png" width="48%">
  <br>
  <em><b>Figure 20 & 21:</b> Grafana Spring Boot Micrometer dashboard — Overview, Uptime & CPU Load (left) and JVM Heap / Non-Heap Memory Breakdown (right).</em>
</p>

<p align="center">
  <img src="docs/18-grafana-springboot-dashboard-part3.png" width="75%">
  <br>
  <em><b>Figure 22:</b> Grafana HTTP Statistics panel tracking live request rates and response latency across microservices.</em>
</p>

<p align="center">
  <img src="docs/19-prometheus-alert-firing.png" width="48%">
  &nbsp; &nbsp;
  <img src="docs/20-discord-alertmanager-incident.png" width="48%">
  <br>
  <em><b>Figure 23 & 24:</b> Prometheus evaluating <code>MicroserviceDown</code> in <code>FIRING</code> state during chaos testing (left), and Alertmanager delivering both <code>🚨 [FIRING]</code> and <code>✅ [RESOLVED]</code> incident alerts to Discord (right).</em>
</p>

## ⚠️ 9. Troubleshooting & Engineering Challenges Solved

During the deployment, stabilization, and observability integration of this multi-service DevSecOps platform, seven real-world infrastructure and configuration challenges were diagnosed and resolved:

---

### 1. `containerd` Restart Timeout & Kubernetes API Connection Refused
* **Symptom:**
  * Running `sudo systemctl restart containerd` on `k8s-worker-01` failed with:
    `Job for containerd.service failed because a timeout was exceeded.`
  * Kubernetes API server requests occasionally failed with `dial tcp 192.168.92.129:6443: connect: connection refused`.
* **Root Cause:** Stale `containerd` daemon processes remained locked onto active `kubelet` containers alongside a leftover UNIX socket lock file (`/run/containerd/containerd.sock`), blocking clean service restarts and delaying `kube-apiserver` initialization.
* **Resolution:**
  1. Verified disk capacity (`df -h / /var/lib/containerd`) and inspected daemon logs (`journalctl -xeu containerd.service`).
  2. Temporarily stopped `kubelet` to release container hooks, force-killed hung `containerd` processes, removed the stale socket, and restarted both services in sequence:
     ```bash
     sudo swapoff -a
     sudo systemctl stop kubelet
     sudo pkill -9 -x containerd || true
     sudo rm -f /run/containerd/containerd.sock
     sudo systemctl start containerd
     sudo systemctl start kubelet
     ```

---

### 2. Helm Deployment Timeout (`context deadline exceeded`) & Cluster Resource Contention
* **Symptom:**
  * Stage 10 of the Jenkins pipeline (`Helm Deploy to Kubeadm`) timed out after `600s` with:
    `Error: UPGRADE FAILED: context deadline exceeded`
  * Several microservice pods remained stuck in `0/1 Running` or `Pending` states.
* **Root Cause:** Running `replicaCount: 2` across all three Java/Spring Boot microservices (`6` JVM pods total) simultaneously with the full `kube-prometheus-stack` (Prometheus, Grafana, Alertmanager) saturated node CPU, RAM, and disk I/O, preventing pods from passing Actuator readiness probes within Helm's timeout window.
* **Resolution:**
  1. Immediately scaled down active deployments to free cluster resources:
     ```bash
     kubectl scale deployment -n enterprise-apps --all --replicas=1
     ```
  2. Updated `replicaCount` from `2` to `1` in `helm-chart/values.yaml` and pushed the change to `main` so subsequent CI/CD runs maintain balanced resource allocation across the 3-node cluster.

---

### 3. Post-Reboot Control Plane `CrashLoopBackOff`, Swap Re-Activation & `Unknown` Pods
* **Symptom:**
  * Following a full VM cluster reboot (`k8s-master-01`, `k8s-worker-01`, `k8s-worker-02`), `kube-apiserver` experienced slow startup (`0/1`), causing `kube-controller-manager` and `kube-scheduler` to enter `CrashLoopBackOff` (`230+` restarts).
  * Pods previously scheduled on worker nodes became orphaned in `Unknown` status across `enterprise-apps` and `monitoring`.
* **Root Cause:**
  1. **Boot Storm:** Simultaneous startup of Jenkins, SonarQube, `etcd`, and Kubernetes control-plane components on `k8s-master-01` (`7.7 GiB` RAM) starved `kube-apiserver` during initialization.
  2. **Staggered Node Readiness:** Worker nodes came online after the control plane marked their previous pods as `Unknown`.
  3. **Swap Persistence:** Linux automatically re-enables swap on reboot unless commented out in `/etc/fstab`, which breaks `kubelet`.
* **Resolution:**
  1. Permanently disabled swap across all cluster nodes:
     ```bash
     sudo swapoff -a && sudo sed -i '/ swap / s/^\(.*\)$/#\1/g' /etc/fstab
     ```
  2. Adopted a staggered boot sequence (`k8s-master-01` booted first and verified `Ready` before powering on worker nodes).
  3. Force-deleted all orphaned `Unknown` pods so controllers automatically rescheduled healthy instances:
     ```bash
     kubectl get pods -A | awk '$4=="Unknown" {print $1, $2}' | xargs -r -n2 kubectl delete pod --force --grace-period=0 -n
     ```

---

### 4. Grafana Crash Loop (`Exit Code 143`) Due to Premature Liveness Probe
* **Symptom:**
  * The `monitoring-grafana` pod repeatedly restarted (`Exit Code: 143` / `SIGTERM`), remaining stuck at `2/3 Running` and causing `helm upgrade --install monitoring` to fail with `context deadline exceeded`.
  * `kubectl describe pod` showed:
    `Liveness probe failed: Get "http://<POD_IP>:3000/healthz": context deadline exceeded`
* **Root Cause:** On initial startup, Grafana `13.3.2` required longer than the default `60s` `initialDelaySeconds` (`160s` total before termination) to execute SQLite database migrations, initialize Bleve search indexing, and provision dashboards on `k8s-worker-01`. Ad-hoc `kubectl patch` fixes were overwritten whenever `helm upgrade` executed.
* **Resolution:**
  * Persisted custom probe thresholds directly inside `infrastructure/monitoring-values.yaml`:
    ```yaml
    grafana:
      livenessProbe:
        initialDelaySeconds: 300
        periodSeconds: 15
        timeoutSeconds: 10
    ```
  * Upgraded the Helm release (`--wait --timeout=600s`), stabilizing Grafana at `3/3 Running` with `0` restarts.

---

### 5. Alertmanager Web UI Unreachable Externally (`NodePort 30093`)
* **Symptom:** Prometheus (`:30090`) and Grafana (`:30300`) were accessible externally, but `http://192.168.92.129:30093` refused connections.
* **Root Cause:** The `monitoring-kube-prometheus-alertmanager` service defaulted to `ClusterIP` on port `9093` without a `NodePort` mapping.
* **Resolution:** Patched the service live and declared `NodePort: 30093` permanently under `alertmanager.service` in `infrastructure/monitoring-values.yaml`.

---

### 6. Discord Alert Notifications Silent (YAML Indentation Bug & `null` Routing)
* **Symptom:**
  * When `service-a` was scaled down to `0`, `MicroserviceDown` transitioned to `FIRING` in Prometheus and appeared in Alertmanager, yet no notification reached Discord.
  * Alertmanager UI displayed `namespace="enterprise-apps"` routed to `+ null` instead of `+ discord-notifications`.
* **Root Cause:**
  1. **YAML Indentation Error:** In `infrastructure/monitoring-values.yaml`, `- name: 'discord-notifications'` and `- webhook_url:` were placed at column `0` (unindented), causing `Prometheus Operator`'s `config-reloader` to reject the configuration and fall back to the default `null` receiver.
  2. **Alert Noise Filtering:** Routing all cluster alerts to Discord would flood the channel with built-in system alerts (`Watchdog`, `InfoInhibitor`, `kube-system`).
* **Resolution:**
  * Fixed the YAML indentation, set the default root receiver to `'null'`, and configured a dedicated child route targeting only `namespace = "enterprise-apps"` with `send_resolved: true` (delivering both `🚨 [FIRING]` and `✅ [RESOLVED]` notifications to Discord):
    ```yaml
    alertmanager:
      service:
        type: NodePort
        nodePort: 30093
      config:
        global:
          resolve_timeout: 5m
        route:
          group_by: ['alertname', 'service']
          group_wait: 10s
          group_interval: 1m
          repeat_interval: 2h
          receiver: 'null'
          routes:
            - receiver: 'discord-notifications'
              matchers:
                - namespace = "enterprise-apps"
        receivers:
          - name: 'null'
          - name: 'discord-notifications'
            discord_configs:
              - webhook_url: 'YOUR_DISCORD_WEBHOOK_URL'
                send_resolved: true
                title: '{{ if eq .Status "firing" }}🚨 [FIRING]{{ else }}✅ [RESOLVED]{{ end }} {{ .CommonLabels.alertname }} ({{ .CommonLabels.service }})'
                message: '{{ range .Alerts }}**Summary:** {{ .Annotations.summary }}\n**Details:** {{ .Annotations.description }}\n**Severity:** `{{ .Labels.severity }}`\n{{ end }}'
    ```

---

### 7. Safe Environment Teardown, Secondary Disk (`sdb`) Detachment & Secret Sanitization
* **Challenge:** Reclaiming disk space across master/worker nodes, safely removing an extra `30GB` virtual disk (`sdb` / `LABEL=docker-data` mounted at `/var/lib/docker`) from `k8s-master-01` without causing an OS boot failure, and preventing webhook credential leaks in Git.
* **Root Cause:** Removing a disk from hypervisor settings while its mount entry persists in `/etc/fstab` forces Ubuntu into emergency boot mode; committing raw webhook URLs exposes Discord channel secrets.
* **Resolution:**
  1. **Cluster & Cache Cleanup:** Uninstalled Helm releases (`monitoring`, `service-a/b/c`), deleted namespaces (`monitoring`, `enterprise-apps`), pruned Docker volumes/images (`docker system prune -af --volumes`), purged unused `containerd` images on worker nodes (`sudo crictl rmi --prune`), and cleared Trivy/APT caches.
  2. **Safe Disk Detachment:** Stopped Docker, unmounted `/var/lib/docker`, removed the `LABEL=docker-data` entry from `/etc/fstab`, verified mount integrity (`sudo mount -a` and `lsblk -f`), and restarted Docker cleanly on the primary disk (`sda2`) before deleting `Hard Disk 2` in the hypervisor:
     ```bash
     sudo systemctl stop docker docker.socket
     sudo umount /var/lib/docker
     sudo sed -i '/LABEL=docker-data/d' /etc/fstab
     sudo mount -a
     sudo systemctl start docker
     ```
  3. **Secret Sanitization:** Replaced the live Discord Webhook URL in `infrastructure/monitoring-values.yaml` with `'YOUR_DISCORD_WEBHOOK_URL'` prior to repository commits.

## 🔭 9. Future Enhancements

To further evolve this DevSecOps platform toward a multi-cluster, cloud-native production standard, the following architectural upgrades are planned:

* **Dynamic Horizontal Pod Autoscaling (HPA):** Integrate a parameterized `hpa.yaml` template into `helm-chart/templates/` alongside Kubernetes `metrics-server` to automatically scale microservice replicas when CPU or JVM memory utilization exceeds `70%`.
* **Pull-Based GitOps Delivery (ArgoCD):** Decouple Continuous Integration from Continuous Deployment by configuring Jenkins to update image tags in a dedicated GitOps manifest repository monitored by **ArgoCD**, providing drift detection and one-click rollbacks.
* **Domain Routing & TLS Termination (NGINX Ingress & Cert-Manager):** Consolidate external `NodePort` services (`30081–30083`, `30090`, `30300`, `30093`) behind an **NGINX Ingress Controller** with automated TLS certificates via **Cert-Manager**.
* **Dynamic Secrets Management (HashiCorp Vault):** Migrate static Jenkins credentials and Kubernetes secrets to **HashiCorp Vault** with the External Secrets Operator (ESO) for automated secret rotation and short-lived lease lifetimes.
* **Managed Cloud Migration (Amazon EKS & ECR):** Extend the unified Helm chart and Shared Library to support multi-environment promotion (`dev` on `kubeadm` to `prod` on **Amazon EKS**), using **Amazon ECR** for private container storage and **IAM Roles for Service Accounts (IRSA)**.

---

## 📬 10. Contact & Connect

<div align="center">
  <h3>🏗️ Architected & Deployed by</h3>
  <h2>Ahmed Mohamed Abbas Bahij</h2>
  <p><b>Cloud Infrastructure & DevOps Engineer</b></p>

  <a href="https://www.linkedin.com/in/ahmedabbas99" target="_blank">
    <img src="https://img.shields.io/badge/LinkedIn-Connect_Profile-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white" alt="LinkedIn Profile" />
  </a>
  &nbsp;
  <a href="https://github.com/Ahmed-Abbas-1" target="_blank">
    <img src="https://img.shields.io/badge/GitHub-Explore_Repositories-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Profile" />
  </a>
</div>

<hr>

## ⚖️ 11. License

This project is licensed under the **MIT License**. You are free to use, modify, and distribute this software, provided the copyright notice and permission notice are included in all copies. See the [LICENSE](LICENSE) file for details.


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
---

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
The following end-to-end architecture diagram illustrates the complete control flow across our **Event-Driven GitHub & Ngrok Webhook Trigger**, **Centralized Jenkins Shared Library CI/CD Engine**, **Shift-Left DevSecOps Gates (SonarQube & Aqua Trivy)**, **Unified Helm Packaging on a Multi-Node `kubeadm` Cluster**, **Full-Stack Observability (Prometheus & Grafana)**, and **Automated Discord ChatOps Incident Response**:
<p align="center">
  <img src="docs/project-diagram.png" width="100%">
  <br>
  <em><b>Figure 1:</b> System Architecture Diagram </em>
</p>

### 🧩 Architectural Planes Breakdown

* **1. Event-Driven CI & Smart Monorepo Filtering Plane:**
  * Code commits pushed to the **GitHub Monorepo** trigger webhooks through an **Ngrok** tunnel into **Jenkins**.
  * The Shared Library evaluates commit diffs (`git diff --name-only HEAD~1 HEAD`) so **only modified microservices** execute full builds, while untouched services gracefully skip remaining stages.
  * A `post { always }` hook automatically prunes local Docker images (`docker rmi`) and cleans workspaces (`cleanWs()`) to prevent host disk exhaustion.

* **2. Shift-Left DevSecOps Gate Plane:**
  * **SAST & Quality Gate:** Every build executes unit tests and **SonarQube** static analysis, enforced via an internal Docker network webhook (`waitForQualityGate abortPipeline: true`).
  * **Container Vulnerability Scanning:** **Aqua Trivy** dynamically renders an interactive **HTML Security Report** inside Jenkins (`libraryResource('trivy-html.tpl')`) and **blocks builds (`--exit-code 1`)** when unignored `CRITICAL` CVEs are detected.

* **3. Parameterized Helm Delivery Plane:**
  * Instead of maintaining duplicated Kubernetes manifests per service, Jenkins injects dynamic values (`serviceName`, `appPort`, `nodePort`, `image.tag`) into a single unified **`helm-chart/`**.
  * Releases deploy via `helm upgrade --install` into the isolated **`enterprise-apps`** namespace on **`kubeadm`** using ephemeral `Secret file` `kubeconfig` credentials.

* **4. Observability & Self-Healing Alert Plane:**
  * **Telemetry & Dashboards:** Microservices expose **Spring Boot Actuator / Micrometer** metrics scraped automatically every `15s` via **`ServiceMonitor`** resources into **Prometheus** and visualized in **Grafana**.
  * **Proactive Incident ChatOps:** Custom **`PrometheusRule`** thresholds (`MicroserviceDown` and `HighJvmHeapMemory`) evaluate service SLAs and route both **`🚨 [FIRING]`** and **`✅ [RESOLVED]`** alerts through **Alertmanager** to **Discord**.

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

### 🔄 Centralized Shared Library Execution Stages (`standardPipeline.groovy`)

| Stage | Name | Tooling / Mechanism | Gate / Failure Behavior |
| :---: | :--- | :--- | :--- |
| **1 & 2** | **Tools & Dynamic Environment** | `JDK-17`, `Maven-3`, Groovy `Map config` | Binds `SERVICE_NAME`, `APP_PORT`, `NODE_PORT`, and `IMAGE_TAG` (`BUILD_NUMBER`). |
| **3** | **Clone Repository** | Git SCM (`checkout scm`) | Pulls latest commit from `main`. |
| **3.5** | **Monorepo Change Detection** | `git diff --name-only HEAD~1 HEAD` | **Smart Skip:** Bypasses remaining stages if changes do not affect the target service or shared charts/libraries. |
| **4** | **Dynamic Config Injection** | GNU `sed` | Replaces `server.port` and `spring.application.name` inside `application.properties` at runtime. |
| **5** | **Compile Code** | `mvn clean compile` | Fails fast on syntax or dependency resolution errors. |
| **6** | **Test & SAST Analysis** | JUnit 5 + `mvn sonar:sonar` | Executes unit tests and uploads static analysis metrics to SonarQube. |
| **6.5** | **SonarQube Quality Gate** | `waitForQualityGate` (Webhook) | **Blocking Gate (`abortPipeline: true`):** Halts pipeline if code quality thresholds fail. |
| **7** | **Package Artifact** | `mvn package -DskipTests` | Produces executable `target/app.jar`. |
| **8** | **Docker Build & Trivy Scan** | Docker CLI + Aqua Trivy + `HTML Publisher` | Generates interactive HTML report (`libraryResource`), audits `HIGH`, and **blocks (`--exit-code 1`)** on unignored `CRITICAL` CVEs. |
| **9** | **Push Docker Image** | Docker Hub (`withCredentials`) | Authenticates securely via `--password-stdin` and pushes `:${BUILD_NUMBER}` & `:latest`. |
| **10** | **Helm Deploy to Kubeadm** | Helm 3 (`helm upgrade --install`) | Uses ephemeral `Secret file` `kubeconfig` to deploy into `enterprise-apps` namespace with `--wait`. |
| **Post** | **ChatOps & Cleanup** | Discord Webhook + `docker rmi` + `cleanWs()` | Sends `✅` / `❌` build alerts to Discord and prunes local Docker images & workspaces. |

## 🛡️ 4. DevSecOps & Security Governance

Security controls are embedded across every layer of the delivery pipeline and Kubernetes runtime:

* **Zero Hardcoded Credentials:** All registry tokens, SonarQube keys, and Discord webhooks are stored encrypted in the Jenkins Credentials Store and injected strictly at runtime via `withCredentials`.
* **Ephemeral `kubeconfig` Mounting:** Cluster admin credentials (`k8s-kubeconfig`) are mounted as temporary `Secret file` variables exclusively during Stage 10 (`Helm Deploy`) and automatically purged afterward.
* **Shift-Left SAST Enforcement:** SonarQube blocks unverified code from ever being packaged into a container artifact via synchronous webhook Quality Gates.
* **Dual-Pass Container Scanning & CVE TTLs:** Trivy enforces zero unfixed-free `CRITICAL` vulnerabilities (`--exit-code 1`) while managing approved exceptions in `.trivyignore` with mandatory expiration dates (`exp:YYYY-MM-DD`).
* **Minimalist Container Footprint:** Microservices run on `eclipse-temurin:17-jre-alpine`, minimizing OS package attack surfaces.
* **Namespace Isolation & Secret Sanitization:** Application workloads (`enterprise-apps`) are isolated from observability infrastructure (`monitoring`), and all live webhook URLs are sanitized before Git commits.

## 🧰 5. Technology Stack

* **Application & Telemetry:** Java 17 (`eclipse-temurin:17-jre-alpine`), Spring Boot `3.2.5`, Spring Web, Spring Boot Actuator (`/actuator/health`, `/actuator/prometheus`), Micrometer Prometheus Registry, JUnit 5.
* **Build & Dependency Management:** Apache Maven 3 (`mvn clean compile`, `mvn test`, `mvn package`, `sonar-maven-plugin`).
* **CI/CD Orchestration:** Jenkins LTS (`jenkins/jenkins:lts-jdk17`), Centralized Jenkins Shared Library (Groovy DSL: `vars/standardPipeline.groovy` & `resources/trivy-html.tpl`), Pipeline Stage View, HTML Publisher Plugin, Smart Monorepo `git diff` Path Filtering.
* **Source Control & Event Triggers:** Git, GitHub Monorepo, GitHub Webhooks (`POST /github-webhook/`), Ngrok Secure Tunneling.
* **Static Application Security Testing (SAST):** SonarQube LTS Community, Internal Docker Network Webhook (`http://jenkins:8080/sonarqube-webhook/`), Enforced `waitForQualityGate`.
* **Container Security & Reporting (DevSecOps):** Aqua Trivy CLI (Dual-pass `HIGH` audit + `CRITICAL` blocking `--exit-code 1`, Go-template HTML Dashboard generation, JSON artifact archiving, centralized `.trivyignore` with CVE expiration dates).
* **Containerization & Registry:** Docker Engine, Docker Compose (`cicd-net` bridge network), Custom Jenkins Docker Image (`Dockerfile.jenkins`), Docker Hub Registry (versioned `${BUILD_NUMBER}` & `:latest` tags), Automated Post-Build Image & Workspace Pruning (`docker rmi`, `cleanWs()`).
* **Secrets & Identity Governance:** Jenkins Credentials Store (`Username with password`, `Secret text`, and ephemeral `Secret file` mounting for `kubeconfig`), Secret Sanitization in Git.
* **Kubernetes Orchestration:** Multi-Node Kubernetes Cluster bootstrapped via `kubeadm` (`k8s-master-01`, `k8s-worker-01`, `k8s-worker-02`), `containerd` Container Runtime, `kubectl`, Namespace Isolation (`enterprise-apps` & `monitoring`).
* **Infrastructure & Application Packaging:** Helm 3 (Unified Parameterized Chart `helm-chart/` with dynamic `--set` overrides, Actuator `readinessProbe` / `livenessProbe`, and CPU/Memory resource constraints).
* **Observability & Incident Management:** `kube-prometheus-stack`, Prometheus & Prometheus Operator (`ServiceMonitor` auto-discovery & `PrometheusRule` SLAs), Grafana (Spring Boot Micrometer JVM & HTTP Traffic Dashboards), Alertmanager (Namespace-filtered alert routing).
* **ChatOps & Alerting:** Discord Webhooks (Automated CI/CD build status notifications + real-time `[FIRING]` and `[RESOLVED]` SLA incident alerts).

## 📂 6. Repository Structure

The repository follows a clean, enterprise-grade **Monorepo** architecture that strictly separates centralized CI/CD pipeline logic, parameterized Helm templates, host infrastructure provisioning, and individual Spring Boot microservices:

```text
enterprise-devsecops-cicd-k8s/
├── docs/                                         # End-to-End Verification & Execution Screenshots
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

## 📋 7. Prerequisites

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

## 🚀 8. Execution & Deployment Guide

This guide walks through provisioning the CI/CD host, deploying the observability stack on `kubeadm`, configuring Jenkins and SonarQube, enabling automated webhooks, and validating end-to-end delivery and incident alerting.

---

### ⚙️ 8.1 Host Provisioning & CI/CD Stack Deployment

1. **Clone the repository and run the automated host provisioning script:**
   ```bash
   git clone [https://github.com/Ahmed-Abbas-1/jenkins-shared-library.git](https://github.com/Ahmed-Abbas-1/jenkins-shared-library.git)
   cd jenkins-shared-library/infrastructure

   chmod +x setup-host.sh
   ./setup-host.sh
   ```
   *(Installs Docker Engine, Docker Compose, Helm 3, and Ngrok, while configuring `vm.max_map_count=262144` for SonarQube's Elasticsearch engine.)*

2. **Build and launch the custom Jenkins & SonarQube containers:**
   ```bash
   sudo docker-compose up -d --build
   ```
   *(Builds `Dockerfile.jenkins` containing Docker CLI, Aqua Trivy, `kubectl`, and Helm 3, and connects both containers on the internal `cicd-net` bridge network.)*

3. **Verify container status and multi-node `kubeadm` cluster readiness:**
   ```bash
   sudo docker ps
   kubectl get nodes -o wide
   ```

---

### 📊 8.2 Deploying the Observability & Alerting Stack (`kubeadm`)

Deploy `kube-prometheus-stack` into the `monitoring` namespace with custom `NodePort` mappings (`30090` Prometheus, `30300` Grafana, `30093` Alertmanager), tuned Grafana liveness probes (`initialDelaySeconds: 300`), and namespace-scoped Discord alert routing:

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

---

### 🔐 8.3 SonarQube & Jenkins Configuration

#### A. SonarQube Setup (`http://<VM-IP>:9000`)
1. Log in with default credentials (`admin` / `admin`) and update the admin password.
2. Navigate to **My Account** -> **Security** -> **Generate Tokens**, create a **Global Analysis Token** named `jenkins-token`, and copy it.
3. Navigate to **Administration** -> **Configuration** -> **Webhooks** -> **Create**:
   * **Name:** `jenkins-webhook`
   * **URL:** `http://jenkins:8080/sonarqube-webhook/` *(uses internal `cicd-net` DNS)*

#### B. Jenkins Setup (`http://<VM-IP>:8080`)
1. Retrieve the initial administrator password and complete plugin installation:
   ```bash
   sudo docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
   ```
2. Navigate to **Manage Jenkins** -> **Plugins** -> **Available plugins** and install:
   * `SonarQube Scanner`
   * `Docker Pipeline`
   * `Pipeline: Stage View`
   * `HTML Publisher`
3. Enable CSS rendering for Trivy HTML reports under **Manage Jenkins** -> **Script Console**:
   ```groovy
   System.setProperty("hudson.model.DirectoryBrowserSupport.CSP", "")
   ```
4. Prepare a reachable `kubeconfig` file for Jenkins (ensuring `server:` points to `k8s-master-01`'s IP):
   ```bash
   cp ~/.kube/config ~/kubeconfig-jenkins
   ```
5. Add **4 Global Credentials** under **Manage Jenkins** -> **Credentials** -> **System** -> **Global credentials**:

   | Credential ID | Kind | Value / File |
   | :--- | :--- | :--- |
   | `dockerhub-creds` | `Username with password` | Docker Hub Username & Access Token |
   | `sonarqube-token` | `Secret text` | Generated SonarQube Global Analysis Token |
   | `k8s-kubeconfig` | `Secret file` | Upload `~/kubeconfig-jenkins` (delete local copy afterward) |
   | `discord-webhook-url` | `Secret text` | Discord Channel Webhook URL |

6. Configure Build Tools under **Manage Jenkins** -> **Tools**:
   * **JDK installations:** Name: `JDK-17` | Uncheck *Install automatically* | `JAVA_HOME`: `/opt/java/openjdk`
   * **Maven installations:** Name: `Maven-3` | Check *Install automatically* (Latest `3.9.x`)
7. Configure System & Shared Library under **Manage Jenkins** -> **System**:
   * **SonarQube servers:** Name: `SonarQube-Server` | Server URL: `http://sonarqube:9000` | Token: `sonarqube-token`
   * **Global Trusted Pipeline Libraries:**
     * **Name:** `enterprise-shared-library`
     * **Default version:** `main`
     * **Retrieval method:** `Modern SCM` -> `Git` -> Repository URL: `https://github.com/Ahmed-Abbas-1/Enterprise-DevSecOps-K8s-Platform.git`
     * **Advanced -> Library Path:** `jenkins-shared-library`

---

### 🔗 8.4 GitHub Webhooks & Multi-Service Pipeline Jobs

1. **Expose local Jenkins via Ngrok and register the GitHub Webhook:**
   ```bash
   ngrok config add-authtoken <YOUR_NGROK_TOKEN>
   nohup ngrok http 8080 > ~/ngrok.log 2>&1 &
   sleep 3
   curl -s http://localhost:4040/api/tunnels | grep -o 'https://[^"]*ngrok-free.app'
   ```
   In your GitHub repository, navigate to **Settings** -> **Webhooks** -> **Add webhook**:
   * **Payload URL:** `https://<YOUR-NGROK-SUBDOMAIN>.ngrok-free.app/github-webhook/`
   * **Content type:** `application/json` | **Trigger:** `Just the push event`

2. **Create the 3 Jenkins Pipeline Jobs:**
   Create three **Pipeline** items (`service-a-pipeline`, `service-b-pipeline`, and `service-c-pipeline`). For each job:
   * Enable **GitHub hook trigger for GITScm polling** under *Build Triggers*.
   * Select **Pipeline script from SCM** -> **Git** -> Branch `*/main`.
   * Set **Script Path** to `service-a/Jenkinsfile`, `service-b/Jenkinsfile`, and `service-c/Jenkinsfile` respectively.

---

### ✅ 8.5 End-to-End Verification, Load Generation & Chaos Testing

1. **Verify Helm releases, Kubernetes resources, and dynamic service ports:**
   ```bash
   helm list -n enterprise-apps
   kubectl get deployments,pods,svc,servicemonitors,prometheusrules -n enterprise-apps -o wide

   NODE_IP=$(kubectl get nodes -o jsonpath='{.items[0].status.addresses[?(@.type=="InternalIP")].address}')
   curl -s http://$NODE_IP:30081 && echo ""
   curl -s http://$NODE_IP:30082 && echo ""
   curl -s http://$NODE_IP:30083 && echo ""
   ```

2. **Generate HTTP traffic and visualize metrics in Grafana:**
   ```bash
   for i in {1..100}; do
     curl -s http://$NODE_IP:30081/ > /dev/null
     curl -s http://$NODE_IP:30082/ > /dev/null
     curl -s http://$NODE_IP:30083/ > /dev/null
   done
   ```
   Open Grafana at `http://<NODE-IP>:30300` (`admin` / `admin`), navigate to **Dashboards** -> **New** -> **Import**, and import dashboard ID **`4701`** (Spring Boot Micrometer) to inspect live JVM Heap Memory, CPU, and HTTP request rates per service.

3. **Simulate an outage to validate `PrometheusRule` & Discord Alertmanager ChatOps:**
   ```bash
   # Scale service-a to 0 to trigger MicroserviceDown ([FIRING] alert after 1m)
   kubectl scale deployment service-a-deployment -n enterprise-apps --replicas=0

   # Restore replica count to trigger automatic recovery ([RESOLVED] alert)
   kubectl scale deployment service-a-deployment -n enterprise-apps --replicas=1
   ```

---

### 🧹 8.6 Environment Teardown & Resource Cleanup

To cleanly tear down workloads and reclaim cluster storage:
```bash
helm uninstall service-a service-b service-c -n enterprise-apps
helm uninstall monitoring -n monitoring
kubectl delete namespace enterprise-apps monitoring

cd ~/Enterprise-DevSecOps-K8s-Platform/infrastructure
sudo docker-compose down -v
sudo docker system prune -af --volumes
```

## 📸 9. Implementation Stages & Verification (Visual Evidence)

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

## ⚠️ 10. Troubleshooting & Engineering Challenges Solved

During the deployment and observability integration of this multi-service DevSecOps platform, several Kubernetes, Helm, and alerting challenges were diagnosed and resolved:

---

### 1. Helm Deployment Timeout (`context deadline exceeded`) & JVM Resource Contention
* **Symptom:** Stage 10 of the Jenkins pipeline (`Helm Deploy to Kubeadm`) timed out after `600s` with `Error: UPGRADE FAILED: context deadline exceeded`, leaving several microservice pods stuck in `0/1 Running` or `Pending` states.
* **Root Cause:** Running `replicaCount: 2` across all three Spring Boot microservices (`6` JVM pods total) alongside the full `kube-prometheus-stack` saturated node CPU and memory, preventing pods from passing Actuator readiness probes within Helm's timeout window.
* **Resolution:** Scaled active deployments to `1` replica (`kubectl scale deployment -n enterprise-apps --all --replicas=1`) and updated `replicaCount: 1` inside `helm-chart/values.yaml` to maintain balanced resource allocation across the cluster.

---

### 2. Grafana Crash Loop (`Exit Code 143`) Due to Premature Liveness Probe
* **Symptom:** The `monitoring-grafana` pod repeatedly restarted (`Exit Code: 143` / `SIGTERM`), remaining stuck at `2/3 Running` and causing `helm upgrade` to fail with `Liveness probe failed: Get "http://<POD_IP>:3000/healthz": context deadline exceeded`.
* **Root Cause:** On initial startup, Grafana required longer than the default `60s` `initialDelaySeconds` to run SQLite migrations, build search indexes, and provision dashboards. Ad-hoc `kubectl patch` fixes were overwritten whenever `helm upgrade` executed.
* **Resolution:** Persisted custom probe thresholds directly inside `infrastructure/monitoring-values.yaml` and upgraded the release:
  ```yaml
  grafana:
    livenessProbe:
      initialDelaySeconds: 300
      periodSeconds: 15
      timeoutSeconds: 10
  ```

---

### 3. Alertmanager External Exposure (`NodePort 30093`) & Discord Namespace Routing
* **Symptom:** Alertmanager (`:30093`) was initially unreachable externally, and once exposed, `MicroserviceDown` alerts appeared in Alertmanager (`FIRING`) but routed to `+ null` instead of reaching Discord.
* **Root Cause:**
  1. The Alertmanager service defaulted to `ClusterIP` without a `NodePort` mapping.
  2. A YAML indentation misalignment under `receivers` caused Prometheus Operator's `config-reloader` to reject the receiver block and fall back to `null`, while routing all cluster alerts without filtering would flood Discord with system noise (`Watchdog`, `InfoInhibitor`).
* **Resolution:** Exposed Alertmanager on `NodePort: 30093`, corrected the YAML indentation, set the root receiver to `'null'`, and configured a dedicated child route matching only `namespace = "enterprise-apps"` with `send_resolved: true` (delivering both `🚨 [FIRING]` and `✅ [RESOLVED]` notifications to Discord):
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


## 🔭 11. Future Enhancements

To further evolve this DevSecOps platform toward a multi-cluster, cloud-native production standard, the following architectural upgrades are planned:

* **Dynamic Horizontal Pod Autoscaling (HPA):** Integrate a parameterized `hpa.yaml` template into `helm-chart/templates/` alongside Kubernetes `metrics-server` to automatically scale microservice replicas when CPU or JVM memory utilization exceeds `70%`.
* **Pull-Based GitOps Delivery (ArgoCD):** Decouple Continuous Integration from Continuous Deployment by configuring Jenkins to update image tags in a dedicated GitOps manifest repository monitored by **ArgoCD**, providing drift detection and one-click rollbacks.
* **Domain Routing & TLS Termination (NGINX Ingress & Cert-Manager):** Consolidate external `NodePort` services (`30081–30083`, `30090`, `30300`, `30093`) behind an **NGINX Ingress Controller** with automated TLS certificates via **Cert-Manager**.
* **Dynamic Secrets Management (HashiCorp Vault):** Migrate static Jenkins credentials and Kubernetes secrets to **HashiCorp Vault** with the External Secrets Operator (ESO) for automated secret rotation and short-lived lease lifetimes.
* **Managed Cloud Migration (Amazon EKS & ECR):** Extend the unified Helm chart and Shared Library to support multi-environment promotion (`dev` on `kubeadm` to `prod` on **Amazon EKS**), using **Amazon ECR** for private container storage and **IAM Roles for Service Accounts (IRSA)**.

---

## 📬 12. Contact & Connect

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


## ⚖️ 13. License

This project is licensed under the **MIT License**. You are free to use, modify, and distribute this software, provided the copyright notice and permission notice are included in all copies. See the [LICENSE](LICENSE) file for details.


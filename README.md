# Enterprise DevSecOps CI/CD Pipeline: Jenkins Shared Library, Helm & Kubeadm

![Jenkins](https://img.shields.io/badge/Jenkins-D24939?style=for-the-badge&logo=Jenkins&logoColor=white)
![SonarQube](https://img.shields.io/badge/SonarQube-4E9BCD?style=for-the-badge&logo=sonarqube&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Trivy](https://img.shields.io/badge/Trivy-1904DA?style=for-the-badge&logo=aquasecurity&logoColor=white)
![Helm](https://img.shields.io/badge/Helm-0F1689?style=for-the-badge&logo=helm&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubeadm_K8s-326CE5?style=for-the-badge&logo=kubernetes&logoColor=white)
![Discord](https://img.shields.io/badge/ChatOps-5865F2?style=for-the-badge&logo=discord&logoColor=white)

## Architecture Overview
This repository implements a production-grade, **DRY (Don't Repeat Yourself)** DevSecOps CI/CD architecture powered by a centralized **Jenkins Shared Library** (`standardPipeline.groovy`) and a unified **Helm Chart**. 

Instead of maintaining duplicated pipeline scripts and static Kubernetes manifests across repositories, a single parameterized Groovy pipeline dynamically configures, compiles, scans, containerizes, and deploys three distinct Java Spring Boot microservices (`service-a`, `service-b`, and `service-c`) onto a multi-node **Kubernetes (`kubeadm`)** cluster, complete with **GitHub Webhook** automation and **ChatOps notifications**.

---

## Core Engineering Highlights
* **10-Stage Parameterized Shared Library:** Centralizes build, test, security, and deployment logic in `vars/standardPipeline.groovy`.
* **Dynamic Runtime Configuration:** Injects service-specific ports (`8081`, `8082`, `8083`) and application names prior to compilation.
* **Shift-Left Security (DevSecOps):** Integrates **SonarQube** for Static Application Security Testing (SAST) and **Aqua Trivy** for container image vulnerability scanning (`HIGH`/`CRITICAL` CVEs).
* **Unified Helm Packaging:** Replaces hardcoded YAML files with a single reusable Helm Chart (`helm-chart/`) dynamically overridden during deployment.
* **Zero-Touch Webhook Automation & ChatOps:** Triggered automatically on `git push` via **GitHub Webhooks**, delivering real-time build status alerts to **Discord/Slack**.

---

## Project Directory Structure
```text
devops-enterprise-lab/
├── docs/                                  # End-to-end verification screenshots
├── infrastructure/
│   ├── setup-host.sh                      # Automated host provisioning (Docker, Helm, Ngrok)
│   ├── Dockerfile.jenkins                 # Custom Jenkins LTS image with Docker, Trivy, Kubectl & Helm
│   └── docker-compose.yml                 # Deploys Jenkins and SonarQube containers
├── helm-chart/                            # Unified Helm Chart for all microservices
│   ├── Chart.yaml
│   ├── values.yaml
│   └── templates/
│       ├── deployment.yaml
│       └── service.yaml
├── jenkins-shared-library/
│   └── vars/
│       └── standardPipeline.groovy        # Reusable 10-stage Groovy CI/CD pipeline
├── service-a/                             # Microservice A (App Port: 8081 | NodePort: 30081)
├── service-b/                             # Microservice B (App Port: 8082 | NodePort: 30082)
├── service-c/                             # Microservice C (App Port: 8083 | NodePort: 30083)
└── README.md

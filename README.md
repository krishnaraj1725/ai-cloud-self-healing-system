# AI-Powered Cloud Infrastructure Monitoring and Self-Healing System

An AI-powered cloud infrastructure monitoring project that collects system metrics, detects anomalies using Machine Learning, and demonstrates self-healing workflows through a Spring Boot backend.

The project integrates Python, Java, Docker, Kubernetes, Jenkins, Prometheus, Grafana, Terraform, and Ansible.

## Project Overview

This project demonstrates how cloud infrastructure can be monitored using real-time CPU and memory metrics, with an AI-based anomaly detection engine and a simulated recovery mechanism.

It includes automated testing, Docker image building, Kubernetes deployment, and infrastructure automation.

## Architecture

```text
                 System Metrics
                       |
                       v
              Python AI Engine
               (FastAPI + ML)
                       |
              CPU / Memory Metrics
                       |
                       v
              Spring Boot Backend
                       |
              Self-Healing Workflow
               (Simulated Recovery)
                       |
              +--------+--------+
              |                 |
              v                 v
          Prometheus          REST APIs
              |
              v
           Grafana
         Dashboards

       CI/CD Automation
              |
              v
           Jenkins
              |
        Python + Java Tests
              |
          Docker Build
              |
          Minikube / K8s
```

## Key Features

- Real-time CPU and memory monitoring using Python and psutil.
- Machine Learning-based anomaly detection using Isolation Forest.
- FastAPI endpoints for AI monitoring metrics.
- Spring Boot REST APIs for backend services.
- Simulated self-healing and recovery event logging.
- Docker containerization.
- Kubernetes deployment using Minikube.
- Jenkins CI/CD pipeline with automated testing and deployment.
- Prometheus metrics collection.
- Grafana monitoring dashboards.
- Terraform-based Docker infrastructure provisioning.
- Ansible-based Docker container automation.
- GitHub integration for source control and webhook-triggered CI/CD.

## Technology Stack

| Category | Technologies |
|---|---|
| Programming | Python, Java |
| AI / ML | Scikit-learn, Isolation Forest |
| Backend | Spring Boot, FastAPI |
| Monitoring | Prometheus, Grafana |
| Containers | Docker |
| Orchestration | Kubernetes, Minikube |
| CI/CD | Jenkins, GitHub |
| Infrastructure as Code | Terraform |
| Configuration Management | Ansible |
| Operating System | Linux, macOS |
| Build Tool | Maven |

## Project Structure

```text
ai-cloud-self-healing-system/
│
├── .github/
│   └── workflows/
│
├── ai-engine/
│   ├── ai_api.py
│   ├── ai_detector.py
│   ├── monitor.py
│   ├── requirements.txt
│   └── tests/
│
├── backend/
│   └── backend/
│       ├── src/
│       ├── Dockerfile
│       └── pom.xml
│
├── infrastructure/
│   ├── terraform/
│   │   └── main.tf
│   └── ansible/
│       └── docker-monitoring.yml
│
├── kubernetes/
│   ├── backend-deployment.yaml
│   └── backend-service.yaml
│
├── monitoring/
│   ├── docker-compose.yml
│   └── prometheus/
│       └── prometheus.yml
│
├── Jenkinsfile
└── README.md
```

## Prerequisites

Install the following tools:

- Python 3
- Java 21
- Maven
- Docker Desktop
- kubectl
- Minikube
- Jenkins
- Terraform
- Ansible
- Git

## Setup and Execution

### 1. Clone the repository

```bash
git clone https://github.com/krishnaraj1725/ai-cloud-self-healing-system.git

cd ai-cloud-self-healing-system
```

### 2. Start the Python AI Engine

```bash
cd ai-engine

python3 -m venv .venv

source .venv/bin/activate

pip install -r requirements.txt

uvicorn ai_api:app --host 0.0.0.0 --port 8000
```

AI Engine:

`http://localhost:8000`

API documentation:

`http://localhost:8000/docs`

### 3. Start the Spring Boot Backend

Open another terminal:

```bash
cd backend/backend

mvn clean package

mvn spring-boot:run
```

Backend:

`http://localhost:8081`

### 4. Run Python tests

From the project root:

```bash
cd ai-engine

source .venv/bin/activate

python -m pytest tests/ -v
```

### 5. Build the Docker image

From the project root:

```bash
docker build -t ai-cloud-self-healing-backend:v1 backend/backend
```

### 6. Deploy to Kubernetes

Start Minikube:

```bash
minikube start
```

Create the namespace:

```bash
kubectl create namespace cloud-monitoring
```

Load the Docker image:

```bash
minikube image load ai-cloud-self-healing-backend:v1
```

Apply Kubernetes manifests:

```bash
kubectl apply -f kubernetes/backend-deployment.yaml

kubectl apply -f kubernetes/backend-service.yaml
```

Check deployment:

```bash
kubectl get pods -n cloud-monitoring

kubectl get services -n cloud-monitoring
```

**AI Engine connectivity:** The Kubernetes deployment uses `AI_ENGINE_URL` to reach the Python AI Engine running on the host machine. Update the configured host IP in `kubernetes/backend-deployment.yaml` to the reachable IP for your environment. Start Uvicorn with `--host 0.0.0.0` and ensure network access is permitted.

### 7. Access Kubernetes backend

```bash
kubectl port-forward -n cloud-monitoring service/cloud-backend-service 8082:8080
```

Keep this terminal running.

Backend health:

```bash
curl http://localhost:8082/api/health
```

AI predictions:

```bash
curl http://localhost:8082/api/ai/predictions
```

### 8. Monitoring with Prometheus and Grafana

Start monitoring services:

```bash
cd monitoring

docker compose up -d
```

Access:

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

Configure Grafana to use Prometheus as its data source.

The dashboards display application health, CPU and memory usage, JVM metrics, AI monitoring status, and self-healing counters.

### 9. Jenkins CI/CD Pipeline

The Jenkins pipeline automates:

1. GitHub source checkout.
2. Environment and tool verification.
3. Python AI tests.
4. Maven build and Java tests.
5. Docker image creation.
6. Loading the image into Minikube.
7. Kubernetes deployment and rollout verification.

The pipeline is defined in the root `Jenkinsfile`.

### 10. Terraform Infrastructure Automation

Navigate to:

```bash
cd infrastructure/terraform
```

Run:

```bash
terraform init

terraform validate

terraform plan

terraform apply
```

This configuration provisions a Docker Nginx image and container.

### 11. Ansible Automation

Navigate to:

```bash
cd infrastructure/ansible
```

Run:

```bash
ansible-playbook docker-monitoring.yml
```

This playbook ensures the configured Nginx Docker container is running.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | AI Engine status |
| GET | `/api/metrics` | CPU, memory and anomaly metrics |
| GET | `/metrics` | AI Engine Prometheus metrics |
| GET | `/api/health` | Backend health |
| GET | `/api/ai/predictions` | AI predictions |
| POST | `/api/self-healing/execute` | Execute simulated recovery workflow |
| GET | `/api/self-healing/events` | Retrieve recovery event history |

## Testing and Validation

The project includes:

- Python API tests using Pytest.
- Java backend tests using Maven.
- Docker image build verification.
- Kubernetes deployment rollout verification.
- Prometheus metrics validation.
- End-to-end backend-to-AI Engine integration testing.

Latest verified CI/CD run: Jenkins Build #6.

## Project Limitations

- This is a local development and demonstration project, not a production cloud deployment.
- Self-healing actions are simulated; they do not automatically repair real cloud infrastructure.
- AI anomaly detection is based on collected system metrics and a trained Isolation Forest model.
- Kubernetes-to-host AI Engine connectivity requires a reachable host IP and appropriate network configuration.
- Minikube is used for local Kubernetes practice.

## Future Improvements

- Deploy the system to AWS.
- Integrate AWS CloudWatch.
- Add Kubernetes-based automated recovery actions.
- Improve anomaly detection with historical metrics.
- Add authentication and role-based access control.
- Implement alert notifications.
- Add automated integration tests.

## Author

**KrishnaRaj C**

Aspiring DevOps & AWS Cloud Engineer

GitHub: https://github.com/krishnaraj1725

Project Repository: https://github.com/krishnaraj1725/ai-cloud-self-healing-system

---

*Built as a hands-on DevOps, cloud monitoring, AI, and infrastructure automation portfolio project.*
## Project Screenshots

### 1. Grafana Monitoring Dashboard

![Grafana Dashboard](screenshots/01-grafana-dashboard.png)

### 2. Jenkins CI/CD Pipeline

![Jenkins Pipeline](screenshots/02-jenkins-pipeline.png)

### 3. Kubernetes Deployment

![Kubernetes Deployment](screenshots/03-kubernetes-deployment.png)

### 4. Python AI Engine API

![AI Engine API](screenshots/04-ai-engine-api.png)

### 5. GitHub Repository

![GitHub Repository](screenshots/05-github-project.png)
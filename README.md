# AWS DevOps Project — Spring Boot on ECS Fargate

A production-ready DevOps project demonstrating containerised Java application deployment on AWS using infrastructure-as-code and a fully automated CI/CD pipeline. Deployed to **eu-west-1 (Ireland)**.

## Architecture

```
                         ┌──────────────────────────────────┐
   Developer             │        AWS Cloud (eu-west-1)      │
      │                  │                                   │
      │  git push        │  ┌─────────────────────────────┐ │
      ▼                  │  │            VPC               │ │
 ┌─────────┐             │  │                              │ │
 │ GitHub  │──CI/CD──►   │  │  ┌──────────┐  ┌─────────┐ │ │
 │ Actions │  Pipeline   │  │  │  Public  │  │ Private │ │ │
 └─────────┘             │  │  │ Subnets  │  │ Subnets │ │ │
      │                  │  │  │   ALB    │  │  ECS    │ │ │
      │                  │  │  │          │  │ Fargate │ │ │
      ▼                  │  │  └────┬─────┘  └────▲────┘ │ │
 ┌─────────┐             │  │       │              │      │ │
 │   ECR   │◄───push     │  │       └──────────────┘      │ │
 │  (image │             │  │         HTTP :80             │ │
 │  store) │─────pull────┼──┼──────────────────────────►  │ │
 └─────────┘             │  │                              │ │
                         │  └──────────────────────────────┘ │
                         │                                   │
                         │   CloudWatch Logs & Monitoring    │
                         └──────────────────────────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Application | Java 21, Spring Boot 3, embedded Tomcat |
| Build | Apache Maven |
| Containerisation | Docker (multi-stage build) |
| Container Registry | Amazon ECR |
| Compute | AWS ECS Fargate |
| Load Balancing | AWS Application Load Balancer |
| Networking | AWS VPC, public/private subnets, NAT Gateway |
| Infrastructure as Code | Terraform |
| CI/CD | GitHub Actions |
| Monitoring | AWS CloudWatch (Container Insights + Log Groups) |
| Auto-scaling | AWS Application Auto Scaling (CPU-based) |

## Project Structure

```
aws-devops-project/
├── src/
│   ├── main/
│   │   ├── java/com/devops/demo/
│   │   │   ├── DemoApplication.java       # Spring Boot entry point
│   │   │   └── controller/
│   │   │       └── ApiController.java     # REST endpoints
│   │   └── resources/
│   │       └── application.properties     # App config (reads env vars)
│   └── test/
│       └── java/com/devops/demo/
│           └── ApiControllerTest.java     # JUnit 5 + MockMvc tests
├── pom.xml                                # Maven build file
├── Dockerfile                             # Multi-stage Maven + JRE build
├── docker-compose.yml                     # Local development
├── terraform/
│   ├── main.tf             # Provider + backend config
│   ├── variables.tf        # Input variables (region: eu-west-1)
│   ├── outputs.tf          # Output values (ALB URL, ECR URL etc.)
│   ├── vpc.tf              # VPC, subnets, security groups
│   ├── ecr.tf              # ECR repository + lifecycle policy
│   ├── alb.tf              # Application Load Balancer
│   ├── ecs.tf              # ECS cluster, task, service, auto-scaling
│   └── iam.tf              # IAM roles + CloudWatch log group
└── .github/
    └── workflows/
        └── deploy.yml      # GitHub Actions CI/CD pipeline
```

## Prerequisites

- AWS account with programmatic access (Access Key ID + Secret)
- [Terraform](https://developer.hashicorp.com/terraform/install) ≥ 1.7
- [Docker](https://docs.docker.com/get-docker/) installed locally
- [Java 21](https://adoptium.net/) + [Maven](https://maven.apache.org/) installed locally
- [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/install-cliv2.html) configured

## Getting Started

### 1. Run locally with Docker Compose

```bash
docker compose up --build
# App is available at http://localhost:8080
```

### 2. Run tests locally

```bash
mvn test
```

### 3. Provision AWS infrastructure with Terraform

```bash
cd terraform

terraform init
terraform plan
terraform apply   # takes ~3 minutes; deploys to eu-west-1 (Ireland)
```

Outputs:

```
alb_dns_name       = "http://aws-devops-demo-alb-xxxxxxxxxx.eu-west-1.elb.amazonaws.com"
ecr_repository_url = "123456789.dkr.ecr.eu-west-1.amazonaws.com/aws-devops-demo"
```

### 4. Push first image (one-time bootstrap)

```bash
aws ecr get-login-password --region eu-west-1 | \
  docker login --username AWS --password-stdin <ecr_repository_url>

docker build -t <ecr_repository_url>:latest .
docker push <ecr_repository_url>:latest
```

### 5. Configure GitHub Actions secrets

In your GitHub repo → **Settings → Secrets and variables → Actions**:

| Secret | Value |
|--------|-------|
| `AWS_ACCESS_KEY_ID` | Your AWS access key |
| `AWS_SECRET_ACCESS_KEY` | Your AWS secret key |

Every push to `main` now automatically tests → builds → deploys.

## CI/CD Pipeline

```
git push main
     │
     ▼
┌──────────┐    ┌──────────────────┐    ┌──────────────────┐
│   Test   │───►│ Build & Push ECR │───►│  Deploy to ECS   │
│(Maven    │    │(Maven jar +      │    │(ECS rolling      │
│ JUnit 5) │    │ Docker + ECR)    │    │ deployment)      │
└──────────┘    └──────────────────┘    └──────────────────┘
  ❌ Fail = stops here; nothing deployed
```

PRs run tests only. Production deploys happen on merge to `main`.

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | API info (version, environment) |
| GET | `/health` | Health check (polled by ALB every 30s) |
| GET | `/items` | Sample data |

## Tear Down

```bash
cd terraform
terraform destroy
```

## Key DevOps Concepts Demonstrated

- **Infrastructure as Code** — all AWS resources in Terraform; reproducible with one command
- **Containerisation** — multi-stage Docker build (Maven builder → JRE runtime), non-
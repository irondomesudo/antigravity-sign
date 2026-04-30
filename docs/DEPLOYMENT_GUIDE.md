# Deployment Guide

> How to deploy the XML Pipeline to local dev, staging, and production.

---

## Option 1: Docker Compose (Local Development)

### Prerequisites
- Docker 24+
- Docker Compose v2+

### Start Everything

```bash
cd infra/docker

# Start infrastructure only
docker-compose up -d mysql redis zookeeper kafka

# Wait for Kafka to be healthy (~30s)
docker-compose logs -f kafka | grep "started"

# Start all services
docker-compose up -d

# Check status
docker-compose ps
```

### Verify Services

```bash
# Validation Service health
curl http://localhost:8081/actuator/health

# ID Generation health
curl http://localhost:8082/actuator/health

# Redis ping
docker exec pipeline-redis redis-cli ping

# MySQL connectivity
docker exec pipeline-mysql mysql -u pipeline_user -ppipeline_pass -e "SHOW DATABASES;"

# Kafka topics
docker exec pipeline-kafka kafka-topics --list --bootstrap-server localhost:9092
```

### Stop & Clean Up

```bash
docker-compose down          # Stop containers
docker-compose down -v       # Stop + remove volumes (data loss!)
```

---

## Option 2: Kubernetes

### Prerequisites
- kubectl configured
- Kubernetes cluster (Minikube, k3s, EKS, GKE)
- Docker images built and pushed to registry

### Build & Push Docker Images

```bash
# Set your registry
export REGISTRY=registry.example.com/pipeline
export VERSION=$(git rev-parse --short HEAD)

# Build all services
docker build -f infra/docker/Dockerfile.validation \
  -t $REGISTRY/validation-service:$VERSION \
  services/validation-service

docker build -f infra/docker/Dockerfile.idgen \
  -t $REGISTRY/id-generation-service:$VERSION \
  services/id-generation-service

docker build -f infra/docker/Dockerfile.xmlgen \
  -t $REGISTRY/xml-generation-service:$VERSION \
  services/xml-generation-service

docker build -f infra/docker/Dockerfile.consumer \
  -t $REGISTRY/kafka-consumer-service:$VERSION \
  services/kafka-consumer-service

# Push all
docker push $REGISTRY/validation-service:$VERSION
docker push $REGISTRY/id-generation-service:$VERSION
docker push $REGISTRY/xml-generation-service:$VERSION
docker push $REGISTRY/kafka-consumer-service:$VERSION
```

### Deploy to Kubernetes

```bash
# 1. Create namespace
kubectl apply -f infra/k8s/namespace.yaml

# 2. Deploy secrets
kubectl apply -f infra/k8s/common/secrets.yaml

# 3. Deploy Redis
kubectl apply -f infra/k8s/common/redis-deployment.yaml

# 4. Deploy services (update image tags in manifests first)
kubectl apply -f infra/k8s/validation/
kubectl apply -f infra/k8s/id-generation/
kubectl apply -f infra/k8s/xml-generation/
kubectl apply -f infra/k8s/kafka-consumer/

# 5. Deploy API Gateway
kubectl apply -f infra/k8s/gateway/

# 6. Verify
kubectl get pods -n xml-pipeline
kubectl get svc -n xml-pipeline
kubectl get hpa -n xml-pipeline
```

### Monitor Deployments

```bash
# Watch pods
kubectl get pods -n xml-pipeline -w

# Check logs
kubectl logs -f deployment/validation-service -n xml-pipeline

# Check HPA
kubectl describe hpa validation-service-hpa -n xml-pipeline

# Port forward for local access
kubectl port-forward svc/api-gateway 8000:80 -n xml-pipeline
```

### Rollback

```bash
# Check rollout history
kubectl rollout history deployment/validation-service -n xml-pipeline

# Rollback to previous version
kubectl rollout undo deployment/validation-service -n xml-pipeline

# Rollback to specific revision
kubectl rollout undo deployment/validation-service -n xml-pipeline --to-revision=2
```

---

## Option 3: Free K8s Providers

| Provider | Type | Cost | Best For |
|----------|------|------|----------|
| Minikube | Local | Free | Local dev |
| Kind | Local (Docker) | Free | CI testing |
| k3s on Oracle Cloud | Cloud | Free forever | Real cluster |
| Civo | Managed | $250 credits | Easy managed K8s |
| GKE Autopilot | Managed | $300 credits (90 days) | Production-like |

### Oracle Cloud + k3s Setup

```bash
# On Oracle Cloud ARM VM (Always Free)
curl -sfL https://get.k3s.io | sh -

# Get kubeconfig
sudo cat /etc/rancher/k3s/k3s.yaml

# Deploy
kubectl apply -f infra/k8s/
```

---

## Environment Configuration

### Required Environment Variables

| Variable | Service | Default |
|----------|---------|---------|
| `SPRING_REDIS_HOST` | Validation, Consumer | `localhost` |
| `SPRING_REDIS_PORT` | Validation, Consumer | `6379` |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | XML Gen, Consumer | `localhost:9092` |
| `SPRING_DATASOURCE_URL` | Consumer | `jdbc:mysql://localhost:3306/xml_pipeline` |
| `SPRING_DATASOURCE_USERNAME` | Consumer | `pipeline_user` |
| `SPRING_DATASOURCE_PASSWORD` | Consumer | `pipeline_pass` |
| `AWS_S3_BUCKET` | XML Gen | `xml-storage-bucket` |
| `AWS_REGION` | XML Gen | `us-east-1` |
| `SNOWFLAKE_DATACENTER_ID` | ID Gen | `1` |
| `SNOWFLAKE_MACHINE_ID` | ID Gen | `1` |

---

## Health Check Endpoints

All services expose Spring Actuator:

```
GET /actuator/health           # Overall health
GET /actuator/health/readiness # K8s readiness probe
GET /actuator/health/liveness  # K8s liveness probe
GET /actuator/info            # Service info
GET /actuator/metrics         # Micrometer metrics
GET /actuator/prometheus      # Prometheus format (if enabled)
```

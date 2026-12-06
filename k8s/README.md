# Kubernetes deployment

These manifests deploy the Quarkus backend and a single-instance PostgreSQL database into the `ai-platform` namespace. They are a development/small-environment starting point, not a highly available production database architecture.

## 1. Build and publish the backend image

You do not need Docker installed on your workstation if you use the included GitHub Actions workflow. Push the project to GitHub and enable Actions. The workflow `.github/workflows/build-and-push.yml` builds the root `Dockerfile` and publishes an image to GHCR.

Update `k8s/03-backend.yaml` to use the published image, for example:

`ghcr.io/YOUR_GITHUB_OWNER/ai-platform-backend:YOUR_COMMIT_SHA`

For a private GHCR package, create a pull secret and uncomment `imagePullSecrets` in the Deployment:

`kubectl create secret docker-registry registry-credentials -n ai-platform --docker-server=ghcr.io --docker-username=YOUR_GITHUB_USERNAME --docker-password=YOUR_GHCR_TOKEN`

Use a token with package-read access. Do not commit the token.

## 2. Create database credentials

Run this command and enter a strong password when prompted:

`kubectl create namespace ai-platform`

`kubectl create secret generic ai-platform-db-secret -n ai-platform --from-literal=username=platform --from-literal=password='REPLACE_WITH_A_STRONG_PASSWORD'`

If you already applied `00-namespace.yaml`, the namespace command is unnecessary. Avoid putting real passwords in YAML or source control.

## 3. Apply manifests

From the repository root:

`kubectl apply -f k8s/00-namespace.yaml`

`kubectl apply -f k8s/01-configmap.yaml`

`kubectl apply -f k8s/02-postgres.yaml`

Wait for PostgreSQL:

`kubectl rollout status statefulset/postgres -n ai-platform`

Then deploy the backend:

`kubectl apply -f k8s/03-backend.yaml`

`kubectl rollout status deployment/ai-platform-backend -n ai-platform`

## 4. Verify and access

`kubectl get pods,svc,pvc -n ai-platform`

`kubectl logs deployment/ai-platform-backend -n ai-platform`

`kubectl port-forward svc/ai-platform-backend 8080:8080 -n ai-platform`

Open `http://localhost:8080/q/swagger-ui` and `http://localhost:8080/q/health`.

Apply `k8s/04-ingress.example.yaml` only after installing/configuring an Ingress controller and replacing `YOUR_API_DOMAIN`.

## Important production notes

- Prefer managed PostgreSQL for production; configure backups, restore tests, monitoring, encryption, and HA. A single PostgreSQL StatefulSet is a single point of failure.
- Use a managed secret store or external-secrets integration where available; Kubernetes Secrets are base64-encoded and should be protected with RBAC and encryption at rest.
- Set `CORS_ORIGINS` to the exact frontend origin. Do not leave the placeholder in a live environment.
- Configure TLS at the Ingress/load balancer.
- Set CPU/memory requests and limits based on load testing. Add autoscaling only after resource metrics are available.
- Flyway migrations run at application startup. For larger production rollouts, consider a separate migration Job and backward-compatible schema changes before scaling application replicas.
- This deployment includes only the current Quarkus API and PostgreSQL. The Python/LangGraph service, React frontend, Kafka, and agent workers should be added as separate Deployments/Services when those modules are implemented.


## Module 8 workflow orchestrator

Build and publish a separate image from the repository root:

```powershell
docker build -t YOUR_REGISTRY/ai-platform-workflow-orchestrator:0.8.0 ./workflow-orchestrator
docker push YOUR_REGISTRY/ai-platform-workflow-orchestrator:0.8.0
```

Update the image in `05-workflow-orchestrator.yaml`, then deploy:

```powershell
kubectl apply -f k8s/05-workflow-orchestrator.yaml
kubectl rollout status deployment/ai-platform-workflow-orchestrator -n ai-platform
kubectl port-forward service/ai-platform-workflow-orchestrator 8090:8090 -n ai-platform
```

The orchestrator uses the existing PostgreSQL service and Quarkus backend. Keep one replica until a durable worker queue and distributed execution-claim mechanism are implemented.

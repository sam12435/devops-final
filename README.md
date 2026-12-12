# Final Kubernetes Deployment

Sam Yaqoobi — DevOps final

Requirements: Docker Desktop (Linux containers), Minikube, kubectl, Git Bash. Java 17+ for local Maven Wrapper testing. Demo ConfigMap credentials are intentionally disposable, as required by the assignment; never use them in production. 

## Local test (PowerShell)

` .\mvnw.cmd clean package ` then `java -jar target/devops-final-1.0.0.jar`. Open http://localhost:8080/ and http://localhost:8080/api/database (H2 locally). Stop Java with Ctrl+C.

## Deploy

From Git Bash in the project directory: `bash deploy.sh`. This starts Minikube, builds and loads the image, applies all manifests and verifies deployments. Individual apply and verification commands:

| Manifest | Apply | Verify |
|---|---|---|
| mysql-configmap.yaml | `kubectl apply -f mysql-configmap.yaml` | `kubectl get configmap mysql-config` |
| pv.yaml | `kubectl apply -f pv.yaml` | `kubectl get pv` |
| pvc.yaml | `kubectl apply -f pvc.yaml` | `kubectl get pvc` |
| service.yaml | `kubectl apply -f service.yaml` | `kubectl get svc` |
| mysql-deployment.yaml | `kubectl apply -f mysql-deployment.yaml` | `kubectl rollout status deployment/mysql` |
| jenkins-deployment.yaml | `kubectl apply -f jenkins-deployment.yaml` | `kubectl rollout status deployment/jenkins` |
| nexus-deployment.yaml | `kubectl apply -f nexus-deployment.yaml` | `kubectl rollout status deployment/nexus` |
| webapp-deployment.yaml | `kubectl apply -f webapp-deployment.yaml` | `kubectl rollout status deployment/webapp` |

Before applying webapp manually, run `docker build -t devops-final:1.0.0 .` and `minikube image load devops-final:1.0.0`.

## Access (separate PowerShell windows)

- `kubectl port-forward service/jenkins 8083:8080` — http://localhost:8083
- `kubectl port-forward service/nexus 8081:8081` — http://localhost:8081
- `kubectl port-forward service/webapp 8080:8080` — http://localhost:8080

Check `http://localhost:8080/api/database` for MySQL connectivity. To write a record: `curl.exe -X POST "http://localhost:8080/api/messages?content=hello"`. Read at `/api/messages`.

## CI

Push project to your own public GitHub repository. In Nexus, get initial password with `kubectl exec deployment/nexus -- cat /nexus-data/admin.password`; sign in, change password, ensure hosted maven-releases repository permits deployment (enable redeploy for repeated lab builds). In Jenkins, get initial password with `kubectl exec deployment/jenkins -- cat /var/jenkins_home/secrets/initialAdminPassword`; install suggested plugins, add username/password credential `nexus-credentials` using Nexus credentials, create Pipeline job using Pipeline script from SCM, Git, your public URL, branch `*/main`, script path `Jenkinsfile`. Build Now. Verify archived JAR and browse Nexus maven-releases. Do not capture actual admin passwords in report.

The graded pipeline publishes the JAR; the deployment script separately builds and loads the application image into Minikube.

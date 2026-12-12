#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1
minikube start -p devops-recovery --driver=docker --cpus=4 --memory=6144
kubectl config use-context devops-recovery
kubectl get nodes
for file in mysql-configmap.yaml pv.yaml pvc.yaml service.yaml mysql-deployment.yaml jenkins-deployment.yaml nexus-deployment.yaml; do
  kubectl apply -f "$file"
done
docker build -t devops-final:1.0.0 .
minikube -p devops-recovery image load devops-final:1.0.0
kubectl rollout status deployment/mysql --timeout=300s
kubectl apply -f webapp-deployment.yaml
for app in jenkins nexus webapp; do
  kubectl rollout status "deployment/$app" --timeout=600s
done
kubectl get configmaps,deployments,services,pods,pv,pvc
 echo 'Deployment complete.'

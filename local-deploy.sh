# local-deploy.sh
set -euo pipefail
source ./config.sh

echo "☁️ Deploying to ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}"

# 1) 애플리케이션 JAR 전송
echo "📦 Uploading JAR..."
scp -q build/libs/${APP_NAME}-0.0.1-SNAPSHOT.jar \
    ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}/

# 2) config.sh 전송
echo "🔧 Uploading config.sh..."
scp -q config.sh \
    ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}/config.sh

# 3) prometheus.yml 임시 전송
echo "📜 Uploading prometheus.yml..."
scp -q prometheus.yml \
    ${REMOTE_USER}@${REMOTE_HOST}:/tmp/prometheus.yml

# 4) Grafana provisioning 임시 전송
echo "📂 Uploading Grafana provisioning..."
scp -rq grafana/provisioning \
    ${REMOTE_USER}@${REMOTE_HOST}:/tmp/provisioning

# 5) remote-deploy.sh 업로드 및 권한 부여
echo "📥 Uploading remote-deploy.sh..."
scp -q remote-deploy.sh \
    ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}/remote-deploy.sh
ssh -T ${REMOTE_USER}@${REMOTE_HOST} "chmod +x ${APP_DIR}/remote-deploy.sh"

# 6) 원격에서 배포 실행
echo "🚀 Running remote-deploy.sh on server..."
ssh -T ${REMOTE_USER}@${REMOTE_HOST} << EOF
  set -euxo pipefail

  # Prometheus 설정 반영
  sudo mv /tmp/prometheus.yml /etc/prometheus/prometheus.yml
  sudo chown prometheus:prometheus /etc/prometheus/prometheus.yml

  # Grafana provisioning 반영
  sudo rm -rf /etc/grafana/provisioning
  sudo mv /tmp/provisioning /etc/grafana/provisioning
  sudo chown -R grafana:grafana /etc/grafana/provisioning

  # 모니터링 서비스 재시작
  sudo systemctl restart prometheus grafana-server

  # 애플리케이션 재시작
  bash ${APP_DIR}/remote-deploy.sh
EOF# local-deploy.sh
   set -euo pipefail
   source ./config.sh

   echo "☁️ Deploying to ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}"

   # 1) 애플리케이션 JAR 전송
   echo "📦 Uploading JAR..."
   scp -q build/libs/${APP_NAME}-0.0.1-SNAPSHOT.jar \
       ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}/

   # 2) config.sh 전송
   echo "🔧 Uploading config.sh..."
   scp -q config.sh \
       ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}/config.sh

   # 3) prometheus.yml 임시 전송
   echo "📜 Uploading prometheus.yml..."
   scp -q prometheus.yml \
       ${REMOTE_USER}@${REMOTE_HOST}:/tmp/prometheus.yml

   # 4) Grafana provisioning 임시 전송
   echo "📂 Uploading Grafana provisioning..."
   scp -rq grafana/provisioning \
       ${REMOTE_USER}@${REMOTE_HOST}:/tmp/provisioning

   # 5) remote-deploy.sh 업로드 및 권한 부여
   echo "📥 Uploading remote-deploy.sh..."
   scp -q remote-deploy.sh \
       ${REMOTE_USER}@${REMOTE_HOST}:${APP_DIR}/remote-deploy.sh
   ssh -T ${REMOTE_USER}@${REMOTE_HOST} "chmod +x ${APP_DIR}/remote-deploy.sh"

   # 6) 원격에서 배포 실행
   echo "🚀 Running remote-deploy.sh on server..."
   ssh -T ${REMOTE_USER}@${REMOTE_HOST} << EOF
     set -euxo pipefail

     # Prometheus 설정 반영
     sudo mv /tmp/prometheus.yml /etc/prometheus/prometheus.yml
     sudo chown prometheus:prometheus /etc/prometheus/prometheus.yml

     # Grafana provisioning 반영
     sudo rm -rf /etc/grafana/provisioning
     sudo mv /tmp/provisioning /etc/grafana/provisioning
     sudo chown -R grafana:grafana /etc/grafana/provisioning

     # 모니터링 서비스 재시작
     sudo systemctl restart prometheus grafana-server

     # 애플리케이션 재시작
     bash ${APP_DIR}/remote-deploy.sh
   EOF

   echo "✅ Deployment complete!"

echo "✅ Deployment complete!"
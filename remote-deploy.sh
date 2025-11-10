# remote-deploy.sh
set -euxo pipefail

# 절대경로로 APP_DIR 지정
APP_NAME="member-management"
APP_DIR="/home/ubuntu/app"
PROFILE="prod"

# 환경변수 로드
source "${APP_DIR}/config.sh"

cd "${APP_DIR}"

# 기존 프로세스 종료
pkill -f "${APP_NAME}" || true

echo "✅ Previous process stopped"

# 새 JAR 기동
echo "🔄 Starting new application instance..."
nohup java -jar "${APP_DIR}/${APP_NAME}-0.0.1-SNAPSHOT.jar" \
     --spring.profiles.active="${PROFILE}" \
     > "${APP_DIR}/app.log" 2>&1 &

echo "✅ Application restarted."

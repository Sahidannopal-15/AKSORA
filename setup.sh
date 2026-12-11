#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
for c in git java node npm curl unzip docker; do
  command -v "$c" >/dev/null || { echo "Belum terpasang: $c"; exit 1; }
done

if [ ! -f backend/pom.xml ]; then
  curl -fsS -G https://start.spring.io/starter.zip -o backend.zip \
    -d type=maven-project -d language=java -d bootVersion=4.1.3 -d javaVersion=21 \
    -d groupId=com.aksora -d artifactId=backend -d name=aksora -d packageName=com.aksora \
    -d baseDir=backend -d dependencies=web,data-jpa,security,validation,postgresql,flyway,testcontainers
  unzip -q backend.zip && rm backend.zip
  sed -i.bak '0,/<\/dependencies>/s#</dependencies>#<dependency><groupId>org.springdoc</groupId><artifactId>springdoc-openapi-starter-webmvc-ui</artifactId><version>3.1.0</version></dependency>\n</dependencies>#' backend/pom.xml
  rm backend/pom.xml.bak
  mkdir -p backend/src/main/resources/db/migration
  touch backend/src/main/resources/db/migration/.gitkeep
  cat > backend/src/main/resources/application.properties <<'P'
spring.application.name=aksora
spring.config.import=optional:file:.env[.properties]
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/aksora}
spring.datasource.username=${DB_USER:aksora}
spring.datasource.password=${DB_PASSWORD:aksora}
spring.jpa.hibernate.ddl-auto=none
spring.jpa.open-in-view=false
P
  printf 'DB_URL=jdbc:postgresql://localhost:5432/aksora\nDB_USER=aksora\nDB_PASSWORD=aksora\nJWT_SECRET=\nJWT_EXPIRES_MINUTES=60\nADMIN_EMAIL=\nADMIN_PASSWORD=\nCORS_ORIGINS=http://localhost:5173\n' > backend/.env.example
fi

[ -f frontend/package.json ] || npm create vite@latest frontend -- --template react --no-interactive
(cd frontend && npm install && npm install react-router-dom axios && npm install -D tailwindcss @tailwindcss/vite)
cat > frontend/vite.config.js <<'V'
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({ plugins: [react(), tailwindcss()] })
V
grep -q tailwindcss frontend/src/index.css || { printf '@import "tailwindcss";\n' | cat - frontend/src/index.css > css.tmp && mv css.tmp frontend/src/index.css; }
echo 'VITE_API_URL=http://localhost:8080/api' > frontend/.env.example
[ -f backend/.env ] || cp backend/.env.example backend/.env
[ -f frontend/.env ] || cp frontend/.env.example frontend/.env

docker compose up -d --wait
(cd backend && ./mvnw -B verify)
(cd frontend && npm run lint --if-present && npm run build)

[ -d .git ] || git init -b main
git add .
git update-index --chmod=+x backend/mvnw setup.sh
git commit -m "feat: setup awal project Aksora"
echo "Selesai. Lanjutkan dengan push ke GitHub."

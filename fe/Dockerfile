FROM node:18-alpine AS builder
WORKDIR /app

# Accept individual build-args for each VITE_ variable
ARG VITE_NAVER_CLIENT_ID=""
ARG VITE_NAVER_CLIENT_SECRET=""
ARG VITE_NAVER_REDIRECT_URI=""
ARG VITE_KAKAO_CLIENT_ID=""
ARG VITE_KAKAO_REDIRECT_URI=""
ARG VITE_BACKEND_URL=""

COPY package*.json ./
RUN npm ci
COPY . .


# Write a .env file from build-args so Vite can pick them up at build time.
RUN printf "# Generated during build\n" > .env \
	&& printf "VITE_NAVER_CLIENT_ID=%s\n" "$VITE_NAVER_CLIENT_ID" >> .env \
	&& printf "VITE_NAVER_CLIENT_SECRET=%s\n" "$VITE_NAVER_CLIENT_SECRET" >> .env \
	&& printf "VITE_NAVER_REDIRECT_URI=%s\n" "$VITE_NAVER_REDIRECT_URI" >> .env \
	&& printf "VITE_KAKAO_CLIENT_ID=%s\n" "$VITE_KAKAO_CLIENT_ID" >> .env \
	&& printf "VITE_KAKAO_REDIRECT_URI=%s\n" "$VITE_KAKAO_REDIRECT_URI" >> .env \
	&& printf "VITE_BACKEND_URL=%s\n" "$VITE_BACKEND_URL" >> .env

RUN npm run build

FROM nginx:stable-alpine

# Copy built static files
COPY --from=builder /app/dist /usr/share/nginx/html

# Also copy the .env into the served directory so client code can fetch it at runtime
COPY --from=builder /app/.env /usr/share/nginx/html/.env

# Replace default nginx config with SPA-friendly config (fallback to index.html)
# Add server_name and explicit handling to avoid internal redirect loops.
# Assets should return 404 if not found (not fallback to index.html).
RUN printf 'server {\n\
  listen 80;\n\
  server_name waiit.me;\n\
  root /usr/share/nginx/html;\n\
  index index.html;\n\
\n\
  # Serve static assets directly; return 404 if not found (no SPA fallback)\n\
  location /assets/ {\n\
    try_files $uri =404;\n\
  }\n\
\n\
  # Avoid noisy logs for favicon\n\
  location = /favicon.ico {\n\
    access_log off;\n\
    log_not_found off;\n\
    try_files $uri =404;\n\
  }\n\
\n\
  # SPA fallback: serve index.html for all other routes\n\
  location / {\n\
    try_files $uri $uri/ /index.html;\n\
  }\n\
}\n' > /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

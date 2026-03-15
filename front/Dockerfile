# Stage 1: build
FROM node:18-alpine AS builder

WORKDIR /app

COPY package*.json ./
RUN npm ci --registry=https://registry.npmmirror.com || npm ci

COPY . .

# 构建时传入后端/AI 地址，Docker 部署时用相对路径由 nginx 代理
ARG VUE_APP_API_BASE=/api
ARG VUE_APP_AI_BASE=/ai-api
ENV VUE_APP_API_BASE=$VUE_APP_API_BASE
ENV VUE_APP_AI_BASE=$VUE_APP_AI_BASE

RUN npm run build

# Stage 2: serve with nginx
FROM nginx:alpine

RUN rm /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

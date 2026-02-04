# 管理后台Dockerfile - 多阶段构建，支持ARM和X86
FROM --platform=$BUILDPLATFORM node:18-alpine AS builder

WORKDIR /app

# 构建时环境变量
ARG VITE_AMAP_KEY=8b45a87e420a2eaece7395d276c13b3c
ARG VITE_API_BASE_URL=
ARG VITE_WS_URL=

# 复制package.json并安装依赖
COPY package.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源代码并构建
COPY . .
ENV VITE_AMAP_KEY=$VITE_AMAP_KEY
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
ENV VITE_WS_URL=$VITE_WS_URL
RUN npm run build

# 运行阶段
FROM nginx:alpine

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]

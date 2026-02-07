# 赵村中心小学管理系统 - 管理后台前端
# 多阶段构建，支持跨平台 (ARM64 / AMD64)

# ===== 构建阶段 =====
FROM --platform=$BUILDPLATFORM node:18-alpine AS builder

WORKDIR /build

# 复制 package.json 并安装依赖
COPY package*.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源代码并构建
COPY . .
RUN npm run build

# ===== 运行阶段 =====
# 使用官方 Nginx Alpine 镜像，支持多平台
FROM nginx:1.25-alpine

LABEL maintainer="ZCPS School"
LABEL description="赵村中心小学管理系统-管理后台"
LABEL version="2.0"

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 从构建阶段复制构建产物
COPY --from=builder /build/dist /usr/share/nginx/html

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露端口
EXPOSE 80

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:80/ || exit 1

# 启动 Nginx
CMD ["nginx", "-g", "daemon off;"]

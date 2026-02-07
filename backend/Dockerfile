# 赵村中心小学管理系统 - 后端服务
# 多阶段构建，支持跨平台 (ARM64 / AMD64)

# ===== 构建阶段 =====
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 配置 Maven 阿里云镜像加速
RUN mkdir -p /root/.m2 && \
    echo '<?xml version="1.0" encoding="UTF-8"?>\
    <settings xmlns="http://maven.apache.org/SETTINGS/1.0.0" \
              xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" \
              xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">\
      <mirrors>\
        <mirror>\
          <id>aliyunmaven</id>\
          <mirrorOf>*</mirrorOf>\
          <name>阿里云公共仓库</name>\
          <url>https://maven.aliyun.com/repository/public</url>\
        </mirror>\
      </mirrors>\
    </settings>' > /root/.m2/settings.xml

# 复制 pom.xml 并下载依赖（利用 Docker 缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并构建
COPY src ./src
RUN mvn package -DskipTests -B

# ===== 运行阶段 =====
# 使用 Eclipse Temurin JRE 镜像，支持 ARM64 和 AMD64
FROM eclipse-temurin:17-jre

LABEL maintainer="ZCPS School"
LABEL description="赵村中心小学管理系统后端服务"
LABEL version="2.0"

# 设置时区和语言环境
ENV TZ=Asia/Shanghai
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Duser.language=zh -Duser.country=CN"

RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    tzdata \
    locales \
    && ln -snf /usr/share/zoneinfo/$TZ /etc/localtime \
    && echo $TZ > /etc/timezone \
    && locale-gen en_US.UTF-8 || true \
    && rm -rf /var/lib/apt/lists/*

# 创建非 root 用户运行应用
RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

WORKDIR /app

# 从构建阶段复制 jar 包
COPY --from=builder /build/target/*.jar app.jar

# JVM 参数优化（包含UTF-8编码）
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100 -Djava.security.egd=file:/dev/./urandom -Dfile.encoding=UTF-8"

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

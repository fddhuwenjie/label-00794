# 后端Dockerfile - SSM架构 (Spring + Spring MVC + MyBatis)
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 配置Maven使用阿里云镜像加速
RUN mkdir -p /root/.m2
COPY <<EOF /root/.m2/settings.xml
<?xml version="1.0" encoding="UTF-8"?>
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <name>Aliyun Maven Mirror</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
EOF

# 复制pom.xml并下载依赖
COPY pom.xml .
RUN mvn dependency:resolve -B || true

# 复制源代码并构建
COPY src ./src
RUN mvn package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre

WORKDIR /app

# 复制构建产物
COPY --from=builder /app/target/*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

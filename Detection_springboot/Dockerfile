# =============================================
# Spring Boot 后端 Dockerfile
# 多阶段构建，减小最终镜像大小
# =============================================

# ---- 第一阶段：Maven 构建 ----
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
# 先下载依赖（利用 Docker 缓存）
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# ---- 第二阶段：运行环境 ----
FROM openjdk:17-jre-slim
WORKDIR /app

# 复制构建产物
COPY --from=build /app/target/*.jar app.jar

# 复制文件存储目录
RUN mkdir -p /app/files

# Render 自动分配 PORT，Spring Boot 通过 server.port=${PORT} 使用
EXPOSE 9999

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]

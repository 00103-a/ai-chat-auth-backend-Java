# 1. 基础镜像：使用 OpenJDK 17 的精简版（Alpine 体积小）
FROM openjdk:17-jdk-alpine
# 2. 设置工作目录（容器内的路径）
WORKDIR /app
# 3. 复制 jar 包到容器内（注意：target/xxx.jar 是 Maven 打包后的文件名）
COPY target/*.jar app.jar
# 4. 暴露端口（Spring Boot 默认 8080）
EXPOSE 8080
# 5. 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
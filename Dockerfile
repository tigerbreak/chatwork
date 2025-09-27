# 基于官方JRE镜像
FROM eclipse-temurin:23-jdk-jammy

# 设置工作目录
WORKDIR /app

# 复制JAR文件（Jenkins会在构建时复制）
COPY target/*.jar chatapp.jar

# 创建非root用户运行（安全最佳实践）
RUN useradd -m -u 1001 appuser
USER appuser

# 暴露端口（根据你的应用调整）
EXPOSE 8088

# 启动应用，通过环境变量注入配置
ENTRYPOINT ["java", "-jar", "/app/chatapp.jar"]
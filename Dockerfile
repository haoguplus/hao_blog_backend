# 基础镜像 JDK 21 + Maven 3.8 的基础镜像（alpine 轻量版）
FROM maven:3.8-eclipse-temurin-21-alpine as builder

# 工作目录
WORKDIR /app

# 复制代码
COPY pom.xml .
COPY src ./src

# 打包（跳过测试）
RUN mvn package -DskipTests

# 启动命令（注意：jar 包名必须和你实际生成的一致）
CMD ["java","-jar","/app/target/hao_blog_backend-0.0.1-SNAPSHOT.jar","--spring.profiles.active=prod"]
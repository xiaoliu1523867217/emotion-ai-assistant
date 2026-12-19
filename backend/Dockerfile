# syntax=docker/dockerfile:1
# 多阶段构建：Maven 构建 -> JRE 运行
FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre-jammy
ENV TZ=Asia/Shanghai
WORKDIR /app

# 使用非 root 用户运行；上传目录和日志目录需要可写
RUN mkdir -p /app/uploads /app/logs && chown -R 10001:0 /app
COPY --from=build /build/target/ai-springboot-0.0.1-SNAPSHOT.jar /app/app.jar
USER 10001

EXPOSE 1236
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.profiles.active=prod"]

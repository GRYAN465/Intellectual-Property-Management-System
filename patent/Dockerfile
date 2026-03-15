# Stage 1: build
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B

# Stage 2: run
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN adduser -D app && chown -R app:app /app
USER app

COPY --from=builder /build/target/*.jar app.jar

# 配置通过环境变量传入，见 docker-compose
ENV JAVA_OPTS="-Xmx512m"
EXPOSE 8081

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

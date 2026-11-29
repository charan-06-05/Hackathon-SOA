# ===================================================================
# SwiftDispatch Logistics - Notification & Alert Service
# ===================================================================
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY eureka-server/pom.xml ./eureka-server/pom.xml
COPY api-gateway/pom.xml ./api-gateway/pom.xml
COPY auth-service/pom.xml ./auth-service/pom.xml
COPY shipment-service/pom.xml ./shipment-service/pom.xml
COPY tracking-service/pom.xml ./tracking-service/pom.xml
COPY notification-service ./notification-service
RUN mvn clean package -pl notification-service -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=builder /workspace/notification-service/target/*.jar app.jar
EXPOSE 8084
HEALTHCHECK --interval=15s --timeout=5s --retries=5 --start-period=30s \
  CMD curl -f http://localhost:8084/actuator/health || exit 1
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

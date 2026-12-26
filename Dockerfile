# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Runtime stage: smaller image, non-root user
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/orderflow-copilot.jar app.jar
USER 1001
ENV ORDERFLOW_BASE_URL=http://host.docker.internal:8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# Stage 1: Build application
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy Maven configuration and source code
COPY pom.xml .
COPY src ./src

# Build application and prepare runtime dependencies
RUN mvn --batch-mode --no-transfer-progress clean package dependency:copy-dependencies -DincludeScope=runtime

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy AS runtime

WORKDIR /app

# Copy executable application JAR
COPY --from=build /workspace/target/url-shortener-1.0.0.jar ./app.jar

# Copy runtime dependencies
COPY --from=build /workspace/target/dependency ./lib

# Copy application configuration
COPY config ./config

# Create directory for persistent JSON data
RUN mkdir -p /app/data

VOLUME ["/app/data"]

# Start Java application
ENTRYPOINT ["java", "-cp", "app.jar:lib/*", "ru.paraumir.Main"]

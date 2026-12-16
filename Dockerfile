FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn --batch-mode --no-transfer-progress clean package dependency:copy-dependencies -DincludeScope=runtime

FROM eclipse-temurin:21-jre-jammy AS runtime

WORKDIR /app

COPY --from=build /workspace/target/url-shortener-1.0.0.jar ./app.jar

COPY --from=build /workspace/target/dependency ./lib

COPY config ./config

RUN mkdir -p /app/data

VOLUME ["/app/data"]

ENTRYPOINT ["java", "-cp", "app.jar:lib/*", "ru.paraumir.Main"]

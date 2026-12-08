FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace
COPY . .
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:17-jre-jammy

WORKDIR /app
COPY --from=build /workspace/target/ms_security-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8181
USER 10001:10001
ENTRYPOINT ["java", "-jar", "app.jar"]

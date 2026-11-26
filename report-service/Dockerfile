# Збірка з КОРЕНЯ репозиторію:  docker build -f report-service/Dockerfile -t report-service .
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY common common
COPY gallery-service gallery-service
COPY report-service report-service
RUN mvn -q -pl report-service -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/report-service/target/report-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

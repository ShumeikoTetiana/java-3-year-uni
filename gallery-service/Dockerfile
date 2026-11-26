# Збірка з КОРЕНЯ репозиторію:  docker build -f gallery-service/Dockerfile -t gallery-service .
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY common common
COPY gallery-service gallery-service
COPY report-service report-service
RUN mvn -q -pl gallery-service -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/gallery-service/target/gallery-service-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

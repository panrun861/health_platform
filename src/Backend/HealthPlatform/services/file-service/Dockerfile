FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/file-services.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]



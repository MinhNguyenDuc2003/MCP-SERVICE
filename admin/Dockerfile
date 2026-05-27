FROM eclipse-temurin:21-jre-alpine
COPY target/admin*.jar app.jar

# Environment variables are managed in the central .env file

ENTRYPOINT ["java", "-jar", "/app.jar"]
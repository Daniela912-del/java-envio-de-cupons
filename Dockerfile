FROM eclipse-temurin:25 AS build
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src/main ./src/main

RUN chmod +x gradlew && ./gradlew --no-daemon bootJar

FROM eclipse-temurin:25
WORKDIR /app
COPY --from=build /workspace/build/libs/envio-cupons-0.0.1-SNAPSHOT.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
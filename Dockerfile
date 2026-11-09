# Étape 1 : Construire l'application
FROM gradle:9.7.1-jdk21 AS build

WORKDIR /app

COPY . .

RUN gradle build --no-daemon -x test

# Étape 2 : Exécuter l'application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
# etap 1 - budowanie aplikacji mavenem
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# testy odpalane sa osobno w pipeline, tutaj tylko budujemy jara
RUN mvn -B package -DskipTests

# etap 2 - lekki obraz tylko z JRE
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/biblioteka.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

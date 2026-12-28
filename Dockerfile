# Етап 1: компилиране и тестове
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package

# Етап 2: само Java и готовият jar
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN adduser -D paytues
USER paytues
COPY --from=build /build/target/paytues.jar .
EXPOSE 8080
CMD ["java", "-jar", "paytues.jar"]

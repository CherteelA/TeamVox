FROM maven:3.8.5-openjdk-17 AS build

WORKDIR /app
COPY pom.xml .

RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package

FROM eclipse-temurin:17-jdk-focal
WORKDIR /app
COPY --from=build /app/target/InvitationGenerator-0.0.1.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
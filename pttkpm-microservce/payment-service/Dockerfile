# syntax=docker/dockerfile:1.6

FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./pom.xml
COPY payment-service/pom.xml ./payment-service/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -N install
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f payment-service/pom.xml dependency:go-offline

COPY payment-service/src ./payment-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f payment-service/pom.xml package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/payment-service/target/*SNAPSHOT.jar /app/app.jar
EXPOSE 8085
ENTRYPOINT ["java","-jar","/app/app.jar"]


# syntax=docker/dockerfile:1.6

FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./pom.xml
COPY room-asset-service/pom.xml ./room-asset-service/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -N install
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f room-asset-service/pom.xml dependency:go-offline

COPY room-asset-service/src ./room-asset-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f room-asset-service/pom.xml package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/room-asset-service/target/*SNAPSHOT.jar /app/app.jar
EXPOSE 8087
ENTRYPOINT ["java","-jar","/app/app.jar"]


# syntax=docker/dockerfile:1.6

FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./pom.xml
COPY api-gateway/pom.xml ./api-gateway/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -N install
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f api-gateway/pom.xml dependency:go-offline

COPY api-gateway/src ./api-gateway/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f api-gateway/pom.xml package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/api-gateway/target/*SNAPSHOT.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]


FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
ENV MAVEN_OPTS="-Xms64m -Xmx512m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC"
COPY backend/ .
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:17-jre
ARG MODULE
WORKDIR /app
COPY --from=build /build/src/${MODULE}/target/*.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

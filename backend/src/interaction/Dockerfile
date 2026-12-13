FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY backend/src/log/pom.xml log/pom.xml
COPY backend/src/log/src/main log/src/main
COPY backend/src/interaction/pom.xml .
COPY backend/src/interaction/src/main src/main
RUN mvn -B -ntp -f log/pom.xml -DskipTests install && mvn -B -ntp -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/interaction-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8087
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

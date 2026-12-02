FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q -DskipTests package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/pedidos360-consumer-0.0.1.jar app.jar
ENTRYPOINT ["java","-XX:MaxRAMPercentage=55","-jar","/app/app.jar"]

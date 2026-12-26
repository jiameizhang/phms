FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /project
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /project/target/phms-1.0.jar app.jar
RUN mkdir -p runtime/avatars && chown -R 10001:10001 runtime
USER 10001:10001
EXPOSE 8086
ENTRYPOINT ["java","-jar","app.jar"]

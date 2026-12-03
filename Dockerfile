FROM maven:3.9-eclipse-temurin-17 AS build
ARG APP_DIR=.
WORKDIR /workspace
COPY ${APP_DIR}/pom.xml .
COPY ${APP_DIR}/src/main ./src/main
RUN mvn --batch-mode --no-transfer-progress -Dmaven.test.skip=true package \
    && cp target/*.jar /school.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /school.jar .
USER 10001
ENTRYPOINT ["java", "-jar", "school.jar"]

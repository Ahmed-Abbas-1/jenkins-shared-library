FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

ARG APP_PORT=8080
ENV APP_PORT=${APP_PORT}

COPY target/app.jar /app/app.jar

EXPOSE ${APP_PORT}

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

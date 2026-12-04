FROM openjdk:17-jdk-slim-buster

WORKDIR /app

ARG APP_PORT=8080
ENV APP_PORT=${APP_PORT}

COPY target/app.jar /app/app.jar

EXPOSE ${APP_PORT}

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

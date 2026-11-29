# Stage 1: build
FROM gradle:8.14-jdk21 AS build
ARG GITHUB_USER
ARG GITHUB_TOKEN
ENV GITHUB_USER=$GITHUB_USER
ENV GITHUB_TOKEN=$GITHUB_TOKEN
WORKDIR /app

ARG GITHUB_USERNAME
ARG GITHUB_TOKEN

#dos veces, para que funcione tatno del compose como del CI

COPY . .

RUN gradle bootJar -x test \
    -PgithubUsername=${GITHUB_USERNAME} \
    -PgithubToken=${GITHUB_TOKEN}

# Stage 2: runtime
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN mkdir -p /usr/local/newrelic
# El agente se baja de Maven Central: >= 8.25.0 es necesario para capturar logs de logback 1.5.20+ (Spring Boot 4)
ADD https://repo1.maven.org/maven2/com/newrelic/agent/java/newrelic-agent/8.25.1/newrelic-agent-8.25.1.jar /usr/local/newrelic/newrelic.jar
ADD ./newrelic/newrelic.yml /usr/local/newrelic/newrelic.yml

# Copia el JAR con su nombre completo y renómbralo a app.jar
COPY --from=build /app/build/libs/SnippetSearcher-Interpreter-1.0-SNAPSHOT.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java","-javaagent:/usr/local/newrelic/newrelic.jar","-jar","/app/app.jar"]
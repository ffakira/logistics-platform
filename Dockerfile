ARG SERVICE

FROM eclipse-temurin:25-jdk AS build

ARG SERVICE

WORKDIR /workspace

COPY ${SERVICE}/pom.xml ./pom.xml
COPY ${SERVICE}/mvnw ./mvnw
COPY ${SERVICE}/.mvn/ ./.mvn/
COPY ${SERVICE}/src/ ./src/

RUN chmod +x ./mvnw \
    && ./mvnw -B -DskipTests package

FROM eclipse-temurin:25-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 --create-home app

WORKDIR /app

COPY --from=build --chown=app:app /workspace/target/*.jar app.jar

USER app

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

ARG SERVICE

FROM eclipse-temurin:25-jdk AS build

ARG SERVICE

WORKDIR /workspace

# Root Maven reactor and wrapper
COPY pom.xml ./pom.xml
COPY mvnw ./mvnw
COPY .mvn/ ./.mvn/

# All module POMs are needed for reactor model resolution
COPY api-gateway/pom.xml ./api-gateway/pom.xml
COPY config-server/pom.xml ./config-server/pom.xml
COPY siscomex-integration-service/pom.xml ./siscomex-integration-service/pom.xml
COPY discovery-server/pom.xml ./discovery-server/pom.xml
COPY import-management-service/pom.xml ./import-management-service/pom.xml

# Only copy the source code for the requested service
COPY ${SERVICE}/src/ ./${SERVICE}/src/

RUN chmod +x ./mvnw \
    && ./mvnw -B -ntp -pl "${SERVICE}" -am -DskipTests package

FROM eclipse-temurin:25-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 --create-home app

WORKDIR /app

ARG SERVICE

COPY --from=build --chown=app:app /workspace/${SERVICE}/target/*.jar app.jar

USER app

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

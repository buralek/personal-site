# syntax=docker/dockerfile:1

# --- build -------------------------------------------------------------------
# The backend has no Maven wrapper, so the official Maven image supplies Maven
# on the same Temurin major as the runtime below.
FROM maven:3.9.16-eclipse-temurin-26 AS build
WORKDIR /build

# Dependencies first, so a source-only change reuses this layer.
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B dependency:go-offline

# Tests are not run here: the context test needs Testcontainers, which cannot
# start containers from inside `docker build`. They run on the host via `mvn test`.
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B package -DskipTests

# Split the fat jar into Spring Boot's layers, ordered by how often they change.
RUN java -Djarmode=tools -jar target/backend-*.jar \
        extract --layers --launcher --destination /extracted

# --- runtime -----------------------------------------------------------------
FROM eclipse-temurin:26.0.2.1_1-jre

RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --no-create-home --shell /usr/sbin/nologin app

WORKDIR /app
COPY --from=build /extracted/dependencies/ ./
COPY --from=build /extracted/spring-boot-loader/ ./
COPY --from=build /extracted/snapshot-dependencies/ ./
COPY --from=build /extracted/application/ ./

USER 10001

# 8080 serves the API; 8081 is the management port for actuator endpoints.
EXPOSE 8080 8081

# Exec form keeps the JVM as PID 1, so it receives SIGTERM directly. The heap is
# sized from the container's memory limit, not the host's.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]

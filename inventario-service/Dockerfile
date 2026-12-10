# Contexto de construccion: raiz del repositorio (ver docker-compose.yml)

# ---------- Etapa 1: compilacion ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY usuarios-service/pom.xml usuarios-service/pom.xml
COPY inventario-service/pom.xml inventario-service/pom.xml
COPY pedidos-service/pom.xml pedidos-service/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY frontend-service/pom.xml frontend-service/pom.xml
COPY inventario-service/src inventario-service/src
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -q -B -DskipTests -pl inventario-service -am package

# ---------- Etapa 2: ejecucion ----------
FROM eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 1001 spring
WORKDIR /app
COPY --from=build /workspace/inventario-service/target/inventario-service.jar app.jar
USER spring
EXPOSE 8082
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Bogota"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

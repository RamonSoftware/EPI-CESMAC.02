# ---------- Etapa 1: compilação (Maven + JDK 17) ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copia primeiro os POMs para aproveitar o cache de dependências
COPY pom.xml .
COPY epi-core/pom.xml epi-core/pom.xml
COPY epi-web/pom.xml epi-web/pom.xml
RUN mvn -B -q -DskipTests dependency:go-offline || true

COPY epi-core epi-core
COPY epi-web epi-web
RUN mvn -B -q -DskipTests clean package

# ---------- Etapa 2: execução (somente JRE 17) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

RUN useradd --system --create-home epi
COPY --from=build /app/epi-web/target/epi-web-1.0.0.jar app.jar
RUN chown -R epi:epi /app
USER epi

# Sem DATABASE_URL/EPI_DB_URL, a aplicação usa o H2 em arquivo (./banco) definido em db.properties.
# O disco do plano gratuito do Render é efêmero: para dados permanentes, defina DATABASE_URL
# apontando para um PostgreSQL (veja o README).
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]

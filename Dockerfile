# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Etapa 1: build com Maven
# O repositório local (~/.m2) fica num cache do BuildKit, então as dependências
# só são baixadas de novo quando o pom.xml muda.
# ---------------------------------------------------------------------------
FROM maven:3.9.9-eclipse-temurin-22 AS build
WORKDIR /build

COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -DskipTests package \
 && cp target/terra-*.war app.war

# Separa o war em camadas (dependências, loader, código da aplicação) para que
# um rebuild só troque a camada do código, e não as dezenas de MB de libs.
RUN java -Djarmode=tools -jar app.war extract --layers --launcher --destination extracted

# ---------------------------------------------------------------------------
# Etapa 2: execução só com a JRE, como usuário sem privilégios
# ---------------------------------------------------------------------------
FROM eclipse-temurin:22-jre
WORKDIR /app

RUN groupadd --system terra \
 && useradd --system --gid terra --no-create-home --shell /usr/sbin/nologin terra

# Da camada que menos muda para a que mais muda
COPY --from=build --chown=terra:terra /build/extracted/dependencies/ ./
COPY --from=build --chown=terra:terra /build/extracted/spring-boot-loader/ ./
COPY --from=build --chown=terra:terra /build/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=terra:terra /build/extracted/application/ ./

USER terra
EXPOSE 3000

# ---------------------------------------------------------------------------
# Variáveis de ambiente
#
# Obrigatórias: informe no deploy (docker run -e / --env-file, compose, k8s Secret).
# Não ficam definidas na imagem porque são segredos ou dependem do ambiente:
# um ENV aqui ficaria gravado na imagem e visível em `docker inspect`/`docker history`.
#   DB_URL           URL JDBC do Postgres (ex.: jdbc:postgresql://db:5432/terra)
#   DB_USER          usuário do banco
#   DB_PASSWORD      senha do banco
#   KEYCLOAK_URL     issuer do realm (ex.: https://auth.exemplo.com/realms/terra)
#   KEYCLOAK_SECRET  client secret do client "terra-app" no Keycloak
# ---------------------------------------------------------------------------

# Opcionais: valores padrão de produção, sobrescreva com -e quando precisar.
ENV SPRING_PROFILES_ACTIVE="" \
    JPA_DDL_AUTO="none" \
    JPA_SHOW_SQL="false" \
    API_DOCS_ENABLED="false" \
    JWT_ALLOWED_CLIENTS="terra-app"

# JVM: usa até 75% da memória do container; JAVA_OPTS permite ajustes no deploy.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError" \
    JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS org.springframework.boot.loader.launch.WarLauncher"]

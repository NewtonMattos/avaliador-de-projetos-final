# ============================================================
# Etapa 1 (build): compila o projeto com Maven + JDK 17
# ============================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# baixa as dependências primeiro (fica em cache se o pom.xml não mudar)
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

# ============================================================
# Etapa 2 (runtime): imagem final pequena, só com o JRE
# ============================================================
FROM eclipse-temurin:17-jre
WORKDIR /app

# não roda como root dentro do container
RUN useradd --system --create-home spring
USER spring

COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

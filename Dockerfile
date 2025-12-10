# Estágio de Build
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Estágio de Execução (Otimizado para Free Tier)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Limita a memória do Java a 300MB para sobrar espaço para o Sistema Operativo do container
ENTRYPOINT ["java", "-Xmx300m", "-Xss512k", "-jar", "app.jar"]
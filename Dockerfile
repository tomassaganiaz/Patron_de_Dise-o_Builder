# ============================================================
#  Dockerfile - Sistema Bancario (Builder + Singleton)
#  Multi-stage build: compila con Maven, ejecuta con JRE
# ============================================================

# ------ Etapa 1: Compilación ------
FROM maven:3.9.9-eclipse-temurin-11 AS builder

WORKDIR /app

# Copiar archivos de configuración y descargar dependencias
# (esto se cachea mientras pom.xml no cambie)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar el código fuente y compilar
COPY src ./src
RUN mvn package -B -DskipTests

# ------ Etapa 2: Ejecución ------
FROM eclipse-temurin:11-jre

WORKDIR /app

# Copiar el JAR compilado desde la etapa anterior
COPY --from=builder /app/target/*.jar /app/app.jar

# El directorio para el archivo de auditoría
VOLUME ["/app/logs"]

# Puerto para posibles extensiones (API, monitoreo, etc.)
EXPOSE 8080

# Punto de entrada
CMD ["java", "-jar", "/app/app.jar"]

# Build stage - Usamos imagen multi-arch para compatibilidad x86/ARM
FROM --platform=$BUILDPLATFORM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage - Usamos BellSoft Liberica JDK que tiene mejor soporte multi-arch
FROM bellsoft/liberica-openjdk-debian:17
WORKDIR /app
COPY --from=builder /app/target/stafford-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# NOTA: BellSoft Liberica tiene excelente soporte multi-arch:
# - linux/amd64 (x86_64)
# - linux/arm64 (ARM 64-bit, Apple Silicon)
# - linux/arm/v7 (ARM 32-bit)
# Imagen basada en Debian para máxima compatibilidad
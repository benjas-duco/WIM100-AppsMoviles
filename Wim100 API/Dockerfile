# ---------- Etapa 1: compilar ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Primero solo el pom: así las dependencias quedan en caché si el código cambia
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Etapa 2: imagen final (solo JRE) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# No correr como root
RUN useradd --system --no-create-home spring
USER spring

COPY --from=build /app/target/*.jar app.jar

# Render inyecta PORT; la app ya lee server.port=${PORT:8080}
EXPOSE 8080

# Limita la memoria de la JVM (útil en planes chicos de Render)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]

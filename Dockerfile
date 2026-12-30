# ---- Stage 1: Build ----
FROM eclipse-temurin:27-jdk AS build
WORKDIR /app

# Copia wrapper y pom primero → Docker cachea las dependencias si no cambia pom.xml
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -q

# Copia código fuente y compila
COPY src ./src
RUN ./mvnw package -DskipTests -q

# ---- Stage 2: Runtime (imagen final, sin JDK ni código fuente) ----
FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

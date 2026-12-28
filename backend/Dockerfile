# ---------- Étape 1 : compilation avec Maven ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copier d'abord les fichiers Maven pour profiter du cache Docker
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copier le code source puis construire le jar
COPY src src
RUN ./mvnw package -DskipTests -B

# ---------- Étape 2 : image d'exécution légère ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Utilisateur non root
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

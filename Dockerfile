# Imagem única: o Vue compilado vai para a pasta static do Spring Boot,
# então front e API ficam no mesmo endereço (sem CORS).

# 1) build do front-end
FROM node:22-alpine AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2) build do back-end com o front dentro
FROM eclipse-temurin:25-jdk AS backend
WORKDIR /app
COPY maverick/.mvn .mvn
COPY maverick/mvnw maverick/pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY maverick/src src
COPY --from=frontend /app/dist src/main/resources/static
RUN ./mvnw -B -q package -DskipTests

# 3) imagem final só com o JRE
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=backend /app/target/*.jar app.jar
USER app
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Xss512k"
EXPOSE 8080
CMD ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]

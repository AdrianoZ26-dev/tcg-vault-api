# Primero compila con Maven y después deja solo Java y el .jar
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Colecciones importadas, con sus imágenes: se cargan la primera vez, con la base de datos vacía
COPY data data
# Los alojamientos gratuitos dan poca memoria
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC"
CMD ["java", "-jar", "app.jar"]

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=demo
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java -Xmx350m -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-demo} -Dserver.port=${PORT:-8080} -jar app.jar"]

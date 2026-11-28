# Stage 1: build the application
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q -Dmaven.test.skip=true package && cp target/central-neuro-proof-*.jar /workspace/app.jar

# Stage 2: runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S proof && adduser -S proof -G proof
USER proof:proof
COPY --from=builder /workspace/app.jar app.jar
ENV SERVER_PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

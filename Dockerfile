# Stage 1: Build the application using Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder
# Set working directory
WORKDIR /app
# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src
# Build the application
RUN mvn clean package -DskipTests

# Stage 2: Create a minimal runtime image
FROM eclipse-temurin:17-jre AS runtime
# Set working directory
WORKDIR /app
# Copy built jar from builder stage
COPY --from=builder /app/target/*.jar app.jar
# Expose port 8080 for Spring Boot
EXPOSE 8080
# Set environment variables if needed
# ENV JAVA_OPTS=""
# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

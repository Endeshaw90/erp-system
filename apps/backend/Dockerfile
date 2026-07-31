# ==========================================
# Stage 1: Build the Spring Boot application
# ==========================================
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Download project dependencies
RUN mvn dependency:go-offline -B

# Copy application source code
COPY src ./src

# Build the executable Spring Boot JAR
RUN mvn clean package -DskipTests


# ==========================================
# Stage 2: Run the Spring Boot application
# ==========================================
FROM eclipse-temurin:17-jre

WORKDIR /app

# Create a non-root application user
RUN useradd --system --create-home spring

# Copy only the executable JAR from the builder stage
COPY --from=builder /app/target/erp-backend-0.0.1-SNAPSHOT.jar /app/app.jar

# Spring Boot application port
EXPOSE 8080

# Run the application as a non-root user
USER spring

# Start the Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

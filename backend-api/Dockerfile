# Multi-stage build to optimize image size
FROM maven:3.9-eclipse-temurin-17 AS build

# Set working directory at project root
WORKDIR /app

# Copy parent POM first
COPY ../pom.xml ./pom.xml

# Copy backend-api module POM
COPY pom.xml ./backend-api/pom.xml

# Copy module source code
COPY src ./backend-api/src

# Build application from project root
WORKDIR /app/backend-api
RUN mvn clean package -DskipTests

# Final image with Java runtime
FROM eclipse-temurin:17-jre-alpine

# Create non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Set working directory
WORKDIR /app

# Copy built JAR from build stage
COPY --from=build /app/backend-api/target/*.jar app.jar

# Expose application port
EXPOSE 8080

# Default environment variables
ENV PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:${PORT}/actuator/health || exit 1

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

# Use Bitnami Spark base image which includes Java and preconfigured Spark
FROM bitnami/spark:3.5.1

# Switch to root user temporarily to install dependencies
USER root

# Install Maven to build the application
RUN apt-get update && \
    apt-get install -y maven && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Set working directory at project root
WORKDIR /app

# Copy parent POM first
COPY ../pom.xml ./pom.xml

# Copy spark-batch module POM
COPY pom.xml ./spark-batch/pom.xml

# Copy module source code
COPY src ./spark-batch/src

# Build application from module
WORKDIR /app/spark-batch
RUN mvn clean package -DskipTests && \
    # Move built JAR to accessible location
    mv target/*.jar /opt/app/app.jar && \
    # Clean Maven temporary files to reduce size
    rm -rf target ~/.m2 && \
    # Remove Maven as it's not needed at runtime
    apt-get remove -y maven && \
    apt-get autoremove -y && \
    # Clean temporary working directory
    rm -rf /app

# Create directory for application
RUN mkdir -p /opt/app

# Switch back to Bitnami user (spark)
USER 1001

# Set final working directory
WORKDIR /opt/app

# Data directory will be mounted as volume in docker-compose
# Data will be available at /opt/app/data

# Execution command is specified in docker-compose.yml
# By default, we don't run anything here to allow flexibility
CMD ["/bin/bash"]

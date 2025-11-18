# Use OpenJDK 17 base image
FROM eclipse-temurin:17-jdk-alpine

# Set working directory
WORKDIR /app

# Copy Maven project files
COPY pom.xml .
COPY src ./src

# Install Maven and build the project
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests

# Set entrypoint to the compiled JAR
CMD ["java", "-jar", "target/cloudkitchen-challenge-1.0-jar-with-dependencies.jar"]

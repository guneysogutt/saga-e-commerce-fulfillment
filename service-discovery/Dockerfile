# Use a slim OpenJDK image compatible with Java 21
FROM openjdk:21-jdk-slim

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Set the working directory inside the container
WORKDIR /app

# Copy the built JAR file from the Maven target directory
# The JAR name typically follows artifactId-version.jar
ARG JAR_FILE=service-discovery/target/service-discovery-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar

# Expose the port the application runs on
EXPOSE 8761

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
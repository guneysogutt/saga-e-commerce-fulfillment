# Use a slim OpenJDK image compatible with Java 21
FROM openjdk:21-jdk-slim

# Set the working directory inside the container
WORKDIR /app

# Copy the built JAR file from the Maven target directory
ARG JAR_FILE=payment-service/target/payment-service-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar

# Expose the application's default port
EXPOSE 8084

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
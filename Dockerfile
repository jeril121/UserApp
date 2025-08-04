# Use a lightweight base image with Java 17
FROM openjdk:17-jdk-slim

# Set the working directory
WORKDIR /app

# Copy the packaged application JAR file from the target directory
# Assuming `mvn package` has been run to create the JAR
COPY target/user-registration-0.0.1-SNAPSHOT.jar userapp.jar

# Expose the application port
EXPOSE 8080

# Define the command to run the application
ENTRYPOINT ["java", "-jar", "userapp.jar"]


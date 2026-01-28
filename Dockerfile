# Use OpenJDK 17 image
FROM eclipse-temurin:17-jdk-alpine


# Create app directory inside container
WORKDIR /app

# Copy JAR file into container
COPY target/Employee_Management_System-0.0.1-SNAPSHOT.jar app.jar

# Expose application port
EXPOSE 8080

# Run the JAR
ENTRYPOINT ["java", "-jar", "app.jar"]

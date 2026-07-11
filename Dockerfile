FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY mvnw .
RUN chmod +x mvnw
COPY .mvn .mvn
COPY pom.xml .

# Download dependencies (cached layer)
RUN ./mvnw dependency:resolve

# Copy source code
COPY src src

# Build the library
RUN ./mvnw clean package -DskipTests

# Run tests
RUN ./mvnw test

# Default command: run examples
CMD ["java", "-jar", "target/notifications-lib-1.0.0.jar"]

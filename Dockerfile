# Stage 1: Build Stage (Maven + JDK 17)
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Use Google's Official Maven Central Mirror to prevent HTTP 429 rate-limits on CI runners
RUN mkdir -p /root/.m2 && printf '<settings><mirrors><mirror><id>google-central</id><url>https://maven-central.storage-download.googleapis.com/maven2/</url><mirrorOf>central</mirrorOf></mirror></mirrors></settings>' > /root/.m2/settings.xml

COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Minimal Hardened Production Runtime (JRE 17 Alpine)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Upgrade Alpine OS packages (patches OS-level CVEs before Trivy scan) & create non-root user
RUN apk update && apk upgrade --no-cache && \
    addgroup -S spring && adduser -S spring -G spring

# Copy ONLY the compiled JAR from Stage 1
COPY --from=builder /build/target/app.jar /app/app.jar
RUN chown -R spring:spring /app

# Switch away from root to non-root user (Task C Mandatory Security Rule)
USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
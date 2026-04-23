# ─────────────────────────────────────────────────────────────────────────────
# Stage 1 — BUILD
# Using the official Gradle image with JDK 21 to compile and package the JAR.
# ─────────────────────────────────────────────────────────────────────────────
FROM gradle:8.7-jdk21 AS builder

WORKDIR /app

# Copy only dependency descriptor files first to leverage Docker layer caching.
# The actual source is copied second so that source changes don't bust the
# dependency-download layer.
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src

# Build the fat JAR, skipping tests (tests run in CI pipelines separately).
RUN gradle build -x test --no-daemon

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2 — RUNTIME
# Slim Eclipse Temurin JRE 21 image for minimal attack surface and image size.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-jammy AS runtime

# Create a non-root user for security best practices.
RUN groupadd --system chatbot && useradd --system --gid chatbot chatbot

WORKDIR /app

# Copy only the built JAR from the builder stage.
COPY --from=builder /app/build/libs/*.jar app.jar

# Change ownership so the non-root user can read the JAR.
RUN chown chatbot:chatbot app.jar

USER chatbot

# Expose the application port.
EXPOSE 8080

# Health-check: ping the webhook verification endpoint.
HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
    CMD curl -f http://localhost:8080/webhook || exit 1

# JVM tuning flags appropriate for containerised environments:
#   -XX:+UseContainerSupport  — respect cgroup CPU/memory limits
#   -XX:MaxRAMPercentage      — use up to 75% of container RAM for the heap
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-jar", "app.jar"]

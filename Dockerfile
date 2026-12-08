# Build stage: compile and package the application with the Maven Wrapper.
# Tests are not run here; CI runs them in the build-and-test job first.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && ./mvnw -B -DskipTests package

# Runtime stage: only the JRE and the packaged jar, run as a non-root user.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 helpdesk
COPY --from=build /workspace/target/*.jar app.jar
USER helpdesk
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
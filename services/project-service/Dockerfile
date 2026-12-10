# Build stage: compile and split the jar into layers, so a code change does not re-ship dependencies.
FROM eclipse-temurin:25-jdk-noble AS build
WORKDIR /src
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon --quiet dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon --quiet bootJar \
 && java -Djarmode=tools -jar build/libs/project-service.jar extract --layers --launcher --destination /layers

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=build /layers/dependencies/ ./
COPY --from=build /layers/spring-boot-loader/ ./
COPY --from=build /layers/snapshot-dependencies/ ./
COPY --from=build /layers/application/ ./
USER 10001:10001
ENV PORT=8081
EXPOSE 8081
# Heap from the container's memory limit; exit on OOM so Kubernetes restarts a clean process.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+ExitOnOutOfMemoryError", "org.springframework.boot.loader.launch.JarLauncher"]

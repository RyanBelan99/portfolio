FROM eclipse-temurin:25-jdk-noble AS build
# sbt itself, checksum-pinned (from the release's .sha256 file).
ADD --checksum=sha256:e6e647d04c8308507080993b0f41bed7e6a2964a3fc3482feeb52514930a8c64 \
    https://github.com/sbt/sbt/releases/download/v2.1.2/sbt-2.1.2.tgz /tmp/sbt.tgz
RUN tar -xzf /tmp/sbt.tgz -C /opt && rm /tmp/sbt.tgz
ENV PATH="/opt/sbt/bin:${PATH}"
WORKDIR /src
# Dependencies first, so they are cached until the build definition changes.
COPY build.sbt .scalafmt.conf ./
COPY project/build.properties project/plugins.sbt project/
RUN sbt -batch update
COPY src src
RUN sbt -batch assembly

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=build /src/target/gateway.jar ./
USER 10001:10001
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+ExitOnOutOfMemoryError", "-jar", "gateway.jar"]

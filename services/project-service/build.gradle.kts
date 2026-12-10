plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

group = "dev.ryanbelan.portfolio"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    // Prometheus format for /actuator/prometheus: JVM memory, request counts and timings, GitHub calls.
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    implementation(libs.commonmark)
    implementation(libs.commonmark.gfm.tables)
    implementation(libs.commonmark.gfm.strikethrough)
    implementation(libs.commonmark.autolink)
    implementation(libs.commonmark.heading.anchor)
    implementation(libs.owasp.sanitizer)

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation(libs.wiremock)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror", "-parameters"))
}

tasks.test {
    useJUnitPlatform()
    // Mockito's agent extends the boot classpath, which disables class-data sharing with a warning.
    jvmArgs("-Xshare:off")
}

// One runnable jar: the plain jar is not used.
tasks.jar {
    enabled = false
}

tasks.bootJar {
    archiveFileName = "project-service.jar"
}

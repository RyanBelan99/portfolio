package dev.ryanbelan.portfolio.projects;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

/** Serves the portfolio's projects: public GitHub repos with the portfolio topic, READMEs rendered. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ProjectServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectServiceApplication.class, args);
    }

    /** One clock for every cache decision, so tests can move time. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}

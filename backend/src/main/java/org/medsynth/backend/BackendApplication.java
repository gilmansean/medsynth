package org.medsynth.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The entry point of the backend application.
 * This class is annotated with @SpringBootApplication, which marks it as a Spring Boot application.
 * <p>
 * The main method is the starting point of the application and is responsible for bootstrapping
 * the Spring application context using SpringApplication.run.
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}

package com.example.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Spring Cloud Config Server Application
 *
 * This server provides centralized configuration management for all microservices
 * in the system. It serves configuration from a Git repository, allowing:
 * - Version-controlled configuration
 * - Environment-specific profiles
 * - Runtime configuration refresh
 *
 * Default port: 8888
 *
 * Usage:
 * - GET /{application}/{profile} - Returns configuration for an application
 * - GET /{application}/{profile}/{label} - Returns configuration with Git label
 *
 * Example: GET /service/default returns service.properties + application.properties
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }

}

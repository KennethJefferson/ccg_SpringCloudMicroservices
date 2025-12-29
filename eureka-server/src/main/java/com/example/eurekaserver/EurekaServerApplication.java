package com.example.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Netflix Eureka Service Registry Application
 *
 * This server acts as the central service registry where all microservices
 * register themselves and discover other services.
 *
 * Key features:
 * - Service registration: Services announce their availability
 * - Service discovery: Clients query for available service instances
 * - Health monitoring: Tracks heartbeats from registered services
 * - Dashboard: Web UI at http://localhost:8761
 *
 * Default port: 8761 (configured via Config Server)
 *
 * Configuration is pulled from Config Server (localhost:8888)
 * See config-repo/eureka.properties for settings
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }

}

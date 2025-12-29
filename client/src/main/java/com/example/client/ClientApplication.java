package com.example.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

/**
 * API Gateway Application using Spring Cloud Gateway
 *
 * This gateway provides:
 * - Single entry point for all microservices
 * - Client-side load balancing via Spring Cloud LoadBalancer
 * - Path rewriting and routing
 * - Service discovery integration with Eureka
 *
 * Routes:
 * - /api/** -> load-balanced to 'service' instances
 *
 * The gateway uses the "lb://" URI scheme which triggers the
 * LoadBalancer to discover service instances from Eureka and
 * distribute requests using round-robin by default.
 *
 * Default port: 8081 (configured via Config Server)
 */
@SpringBootApplication
public class ClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientApplication.class, args);
    }

    /**
     * Configures gateway routes programmatically.
     *
     * This bean defines the routing rules for the gateway:
     * - Requests to /api/** are forwarded to the 'service' microservice
     * - The /api prefix is stripped before forwarding
     * - Load balancing is automatic via the lb:// URI scheme
     *
     * Example:
     * - GET http://localhost:8081/api/hello
     * - Routes to: http://service-instance:port/hello
     *
     * @param builder RouteLocatorBuilder provided by Spring Cloud Gateway
     * @return RouteLocator with configured routes
     */
    @Bean
    RouteLocator gateway(RouteLocatorBuilder builder) {
        return builder.routes()
            // Route: /api/** -> service (load balanced)
            .route("service-route", r -> r
                .path("/api/**")
                .filters(f -> f
                    // Strip /api prefix: /api/hello -> /hello
                    .rewritePath("/api/(?<segment>.*)", "/${segment}")
                )
                // lb:// prefix enables load balancing via Eureka discovery
                .uri("lb://service"))

            // Route: /health -> service health check (load balanced)
            .route("health-route", r -> r
                .path("/health")
                .filters(f -> f
                    .rewritePath("/health", "/health-check")
                )
                .uri("lb://service"))

            .build();
    }

}

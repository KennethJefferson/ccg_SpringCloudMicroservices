package com.example.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Backend Microservice Application
 *
 * This service demonstrates:
 * - Automatic registration with Eureka Service Registry
 * - Configuration from Spring Cloud Config Server
 * - Running multiple instances on random ports
 * - Being discovered and load-balanced by the Gateway
 *
 * The service runs on a random port (server.port=0) to allow
 * multiple instances on the same host. The actual port is captured
 * on startup and returned in the /hello endpoint response.
 *
 * Configuration is pulled from Config Server (localhost:8888)
 * See config-repo/service.properties for settings
 */
@SpringBootApplication
public class ServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }

}

/**
 * REST Controller providing the hello endpoint
 *
 * This controller captures the actual port the service is running on
 * and includes it in the response, which is useful for demonstrating
 * load balancing across multiple instances.
 */
@Controller
@ResponseBody
class HelloController {

    private final AtomicInteger port = new AtomicInteger(0);

    /**
     * Captures the actual port when the web server is initialized.
     * Since we use server.port=0, Spring assigns a random available port.
     */
    @EventListener
    void onStartup(WebServerInitializedEvent event) {
        this.port.set(event.getWebServer().getPort());
    }

    /**
     * Returns a greeting with the current port number.
     * When load balancing across multiple instances, different
     * port numbers will appear in responses, demonstrating
     * round-robin distribution.
     *
     * @return Map containing greeting message and port number
     */
    @GetMapping("/hello")
    Map<String, Object> hello() {
        return Map.of(
            "message", "Hello from Service!",
            "port", port.get(),
            "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Health check endpoint for service verification.
     *
     * @return Map containing status and instance information
     */
    @GetMapping("/health-check")
    Map<String, Object> healthCheck() {
        return Map.of(
            "status", "UP",
            "port", port.get(),
            "service", "backend-service"
        );
    }

}

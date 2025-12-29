# CLAUDE.md - AI Assistant Instructions

## Project Overview

This is a Spring Cloud Microservices demonstration project with four modules:
- **config-server**: Centralized configuration (port 8888)
- **eureka-server**: Service registry (port 8761)
- **service**: Backend microservice (random port)
- **client**: API Gateway with load balancing (port 8081)

## Build and Run Commands

```bash
# Build all modules
mvn clean install

# Run individual services (in order)
cd config-server && mvn spring-boot:run
cd eureka-server && mvn spring-boot:run
cd service && mvn spring-boot:run
cd client && mvn spring-boot:run
```

## Key Architecture Patterns

1. **Config Server Pattern**: All services fetch configuration from central server
2. **Service Discovery**: Services register with Eureka, clients discover dynamically
3. **Client-Side Load Balancing**: Gateway distributes requests using LoadBalancer
4. **API Gateway**: Single entry point with path rewriting

## Important Files

### Config Server
- `ConfigServerApplication.java`: Main class with `@EnableConfigServer`
- `application.properties`: Git repository URI configuration

### Eureka Server
- `EurekaServerApplication.java`: Main class with `@EnableEurekaServer`
- Configuration pulled from Config Server

### Service
- `ServiceApplication.java`: REST controller with `/hello` endpoint
- Uses `@LoadBalanced` REST client builder
- Registers with Eureka using random UUID instance ID

### Client/Gateway
- `ClientApplication.java`: Gateway routes and load-balanced REST client
- Functional routing with `RouterFunction<ServerResponse>`
- Path rewriting from `/api/**` to `/**`

## Configuration Flow

```
Config Server (8888)
    ├── eureka.properties → Eureka Server
    ├── service.properties → Service instances
    └── client.properties → Gateway
```

## Common Modifications

### Add New Endpoint to Service
```java
@GetMapping("/newpath")
public Map<String, String> newEndpoint() {
    return Map.of("message", "Hello from port " + port.get());
}
```

### Add New Gateway Route
```java
.route("new-route", r -> r
    .path("/newapi/**")
    .filters(f -> f.rewritePath("/newapi/(?<segment>.*)", "/${segment}"))
    .uri("lb://service"))
```

### Add New Service
1. Create module with eureka-client and config-client dependencies
2. Add `{servicename}.properties` to config repository
3. Set `spring.application.name={servicename}`

## Testing

```bash
# Test Config Server
curl http://localhost:8888/service/default

# Test Eureka
curl http://localhost:8761/eureka/apps

# Test Service directly (find port in Eureka dashboard)
curl http://localhost:{port}/hello

# Test Gateway load balancing
for i in {1..10}; do curl http://localhost:8081/api/hello; echo; done
```

## Dependencies Version Matrix

| Component | Version |
|-----------|---------|
| Java | 24 |
| Spring Boot | 3.4.1 |
| Spring Cloud | 2024.0.0 |
| Netflix Eureka | 4.2.0 |

## Gotchas

1. **Start Order**: Config Server → Eureka → Services → Gateway
2. **Random Port**: Service uses `server.port=0` - check Eureka for actual port
3. **Instance ID**: Each service instance needs unique ID for multiple instances
4. **Config Repository**: Must be valid Git repository (even local)

## Error Handling

- "No instances available": Service not registered in Eureka yet
- "Connection refused 8888": Config Server not running
- "Load balancer does not contain an instance": Service name mismatch

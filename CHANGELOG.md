# Changelog

All notable changes to the Spring Cloud Microservices project.

## [1.0.0] - 2024-12-29

### Added

#### Config Server Module
- Spring Cloud Config Server implementation
- Git-backed configuration repository support
- Profile-based configuration serving
- Composite property source resolution

#### Eureka Server Module
- Netflix Eureka Service Registry
- Service health monitoring dashboard
- Self-preservation mode configuration
- Instance registration/deregistration

#### Service Module
- Sample backend microservice
- Automatic Eureka registration
- Config Server client integration
- Random port assignment for scaling
- UUID-based instance identification
- Hello endpoint with port information

#### Client/Gateway Module
- Spring Cloud Gateway implementation
- Client-side load balancing with LoadBalancer
- Path rewriting filters
- Functional router configuration
- Discovery client integration

### Technical Features
- Java 24 compatibility
- Spring Boot 3.4.x
- Spring Cloud 2024.0.x (latest)
- Maven multi-module structure
- Actuator endpoints enabled
- GraalVM native image support (optional)

### Documentation
- Comprehensive README with architecture diagram
- Detailed USAGE guide
- CLAUDE.md for AI assistance
- Inline code documentation

## Architecture Decisions

### Why Spring Cloud Config?
- Centralized configuration management
- Version-controlled configuration (Git)
- Environment-specific profiles
- Runtime configuration refresh

### Why Netflix Eureka?
- Mature service registry
- Built-in health checking
- Dashboard UI
- Easy integration with Spring Cloud

### Why Client-Side Load Balancing?
- Service-specific load balancing strategies
- Reduced network hops
- Better fault tolerance
- No single point of failure

### Why Spring Cloud Gateway?
- Reactive, non-blocking
- Integration with service discovery
- Powerful filter chain
- WebFlux-based

## Future Enhancements

### Planned for v1.1.0
- [ ] Circuit breaker with Resilience4j
- [ ] Distributed tracing with Micrometer
- [ ] OAuth2 security integration
- [ ] Rate limiting filters

### Planned for v1.2.0
- [ ] Docker Compose setup
- [ ] Kubernetes deployment manifests
- [ ] Helm charts
- [ ] Prometheus metrics

### Planned for v2.0.0
- [ ] Event-driven messaging with RabbitMQ/Kafka
- [ ] Saga pattern implementation
- [ ] CQRS example
- [ ] Event sourcing

## Migration Notes

### From Spring Cloud 2023.0.x
- Update parent BOM version
- Review deprecated gateway predicates
- Update LoadBalancer configuration

### From Netflix Ribbon
- Migrate to Spring Cloud LoadBalancer
- Update `@LoadBalanced` usage
- Review custom load balancing strategies

# Spring Cloud Microservices Architecture

A complete microservices implementation demonstrating Spring Cloud ecosystem components including centralized configuration, service discovery, client-side load balancing, and API gateway routing.

## Architecture Overview

```
                    +------------------+
                    |   Config Server  |
                    |    (Port 8888)   |
                    +--------+---------+
                             |
              +--------------+--------------+
              |              |              |
    +---------v----+ +-------v------+ +----v--------+
    | Eureka Server| |   Service    | |   Client    |
    |  (Port 8761) | | (Random Port)| | (Port 8081) |
    +--------------+ +--------------+ +-------------+
                             ^              |
                             |              |
                             +--------------+
                           Load Balanced Calls
```

## Modules

### 1. Config Server (`config-server/`)
- **Port**: 8888
- **Purpose**: Centralized configuration management
- **Features**:
  - Git-backed configuration repository
  - Profile-based configuration
  - Real-time configuration refresh

### 2. Eureka Server (`eureka-server/`)
- **Port**: 8761
- **Purpose**: Service registration and discovery
- **Features**:
  - Service health monitoring
  - Self-preservation mode
  - Dashboard UI

### 3. Service (`service/`)
- **Port**: Random (0)
- **Purpose**: Backend microservice
- **Features**:
  - Automatic registration with Eureka
  - Configuration from Config Server
  - Multiple instance support

### 4. Client (`client/`)
- **Port**: 8081
- **Purpose**: API Gateway and load balancer
- **Features**:
  - Spring Cloud Gateway routing
  - Client-side load balancing
  - Path rewriting

## Tech Stack

- **Java**: 24
- **Spring Boot**: 3.4.x
- **Spring Cloud**: 2024.0.x
- **Key Dependencies**:
  - Spring Cloud Config Server/Client
  - Netflix Eureka Server/Client
  - Spring Cloud Gateway
  - Spring Cloud LoadBalancer

## Prerequisites

- Java 24 or higher
- Maven 3.9+
- Git (for config repository)

## Quick Start

### 1. Start Config Server
```bash
cd config-server
mvn spring-boot:run
```
Verify: http://localhost:8888/service/default

### 2. Start Eureka Server
```bash
cd eureka-server
mvn spring-boot:run
```
Verify: http://localhost:8761

### 3. Start Service Instance(s)
```bash
cd service
mvn spring-boot:run
# Start another instance in a new terminal
mvn spring-boot:run
```

### 4. Start Client Gateway
```bash
cd client
mvn spring-boot:run
```
Test: http://localhost:8081/api/hello

## Configuration Repository

The Config Server expects a Git repository with configuration files. Create one with:

```bash
mkdir config-repo && cd config-repo
git init

# Create application.properties (applies to all services)
echo "management.endpoints.web.exposure.include=*" > application.properties

# Create eureka.properties
cat > eureka.properties << 'EOF'
server.port=8761
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
EOF

# Create service.properties
cat > service.properties << 'EOF'
server.port=0
eureka.instance.instance-id=${random.uuid}-${spring.application.name}
EOF

# Create client.properties
cat > client.properties << 'EOF'
server.port=8081
EOF

git add .
git commit -m "Initial configuration"
```

Update `config-server/src/main/resources/application.properties` with your repository path.

## API Endpoints

### Config Server (8888)
| Endpoint | Description |
|----------|-------------|
| `GET /{application}/{profile}` | Get configuration |
| `GET /{application}/{profile}/{label}` | Get configuration with label |

### Eureka Server (8761)
| Endpoint | Description |
|----------|-------------|
| `GET /` | Eureka Dashboard |
| `GET /eureka/apps` | List all registered services |

### Service (Random Port)
| Endpoint | Description |
|----------|-------------|
| `GET /hello` | Returns greeting with port info |

### Client Gateway (8081)
| Endpoint | Description |
|----------|-------------|
| `GET /api/hello` | Load-balanced proxy to service |

## Load Balancing Demo

1. Start multiple service instances
2. Make repeated requests to `http://localhost:8081/api/hello`
3. Observe different port numbers in responses (round-robin)

```bash
for i in {1..10}; do curl http://localhost:8081/api/hello; echo; done
```

## Key Patterns Demonstrated

1. **Centralized Configuration**: All services pull configuration from Config Server
2. **Service Discovery**: Services register with Eureka, clients discover dynamically
3. **Client-Side Load Balancing**: Gateway distributes requests across service instances
4. **API Gateway**: Single entry point with path rewriting and routing

## Troubleshooting

### Config Server Issues
- Ensure Git repository path is correct
- Check if port 8888 is available

### Eureka Registration Issues
- Verify Config Server is running first
- Check network connectivity between services

### Load Balancing Issues
- Ensure multiple service instances are registered
- Check Eureka dashboard for active instances

## References

- [Spring Cloud Config](https://spring.io/projects/spring-cloud-config)
- [Netflix Eureka](https://spring.io/projects/spring-cloud-netflix)
- [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway)
- [Spring Cloud LoadBalancer](https://spring.io/projects/spring-cloud-commons)

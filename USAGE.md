# Usage Guide - Spring Cloud Microservices

## Detailed Setup Instructions

### Step 1: Prepare Configuration Repository

The Config Server requires a Git repository containing configuration files.

```bash
# Create a local config repository
mkdir ~/config-repo
cd ~/config-repo
git init

# Create base configuration (all services)
cat > application.properties << 'EOF'
# Common settings for all microservices
management.endpoints.web.exposure.include=*
management.endpoint.health.show-details=always
logging.level.org.springframework.cloud=DEBUG
EOF

# Create Eureka Server configuration
cat > eureka.properties << 'EOF'
server.port=8761
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
eureka.server.enable-self-preservation=false
EOF

# Create Service configuration
cat > service.properties << 'EOF'
server.port=0
eureka.instance.instance-id=${random.uuid}-${spring.application.name}
spring.application.name=service
EOF

# Create Client/Gateway configuration
cat > client.properties << 'EOF'
server.port=8081
spring.application.name=client
EOF

# Commit the configuration
git add .
git commit -m "Initial microservices configuration"
```

### Step 2: Update Config Server Path

Edit `config-server/src/main/resources/application.properties`:

```properties
# For local file system (Windows)
spring.cloud.config.server.git.uri=file:///C:/Users/YourName/config-repo

# For local file system (Mac/Linux)
spring.cloud.config.server.git.uri=file://${user.home}/config-repo

# For remote Git repository
spring.cloud.config.server.git.uri=https://github.com/your-username/config-repo
```

### Step 3: Start Services in Order

```bash
# Terminal 1 - Config Server (must start first)
cd config-server
mvn spring-boot:run

# Wait for startup, then Terminal 2 - Eureka Server
cd eureka-server
mvn spring-boot:run

# Wait for startup, then Terminal 3 - Service Instance 1
cd service
mvn spring-boot:run

# Terminal 4 - Service Instance 2
cd service
mvn spring-boot:run

# Terminal 5 - Client Gateway
cd client
mvn spring-boot:run
```

## Verifying the Setup

### 1. Verify Config Server

```bash
# Get configuration for 'service' application
curl http://localhost:8888/service/default | jq

# Get configuration for 'eureka' application
curl http://localhost:8888/eureka/default | jq
```

Expected response:
```json
{
  "name": "service",
  "profiles": ["default"],
  "propertySources": [
    {
      "name": "file:///path/to/config-repo/service.properties",
      "source": {
        "server.port": "0",
        "eureka.instance.instance-id": "${random.uuid}-${spring.application.name}"
      }
    },
    {
      "name": "file:///path/to/config-repo/application.properties",
      "source": {
        "management.endpoints.web.exposure.include": "*"
      }
    }
  ]
}
```

### 2. Verify Eureka Server

Open http://localhost:8761 in your browser. You should see:
- Eureka Dashboard
- Registered instances under "Instances currently registered with Eureka"

### 3. Verify Service Registration

```bash
# List all registered applications
curl http://localhost:8761/eureka/apps | xmllint --format -
```

### 4. Verify Load Balancing

```bash
# Make multiple requests and observe different port numbers
for i in {1..10}; do
  echo "Request $i:"
  curl -s http://localhost:8081/api/hello
  echo
  sleep 0.5
done
```

## Common Operations

### Adding a New Service

1. Create new Maven module with dependencies:
   - `spring-cloud-starter-config`
   - `spring-cloud-starter-netflix-eureka-client`

2. Add configuration to config repository:
```bash
cd ~/config-repo
echo "server.port=8090" > newservice.properties
git add newservice.properties
git commit -m "Add newservice configuration"
```

3. Set application name in bootstrap or application properties:
```properties
spring.application.name=newservice
spring.config.import=optional:configserver:http://localhost:8888
```

### Changing Configuration at Runtime

1. Update configuration in Git repository:
```bash
cd ~/config-repo
echo "new.property=value" >> service.properties
git commit -am "Add new property"
```

2. Trigger refresh on the service:
```bash
curl -X POST http://localhost:{service-port}/actuator/refresh
```

### Scaling Services

To run multiple instances of the same service:

```bash
# Each instance gets a random port due to server.port=0
cd service
mvn spring-boot:run &
mvn spring-boot:run &
mvn spring-boot:run &
```

All instances will automatically register with Eureka and be available for load balancing.

## Advanced Configurations

### Profile-Based Configuration

Create profile-specific files in config repository:

```bash
# Development profile
cat > service-dev.properties << 'EOF'
logging.level.root=DEBUG
spring.jpa.show-sql=true
EOF

# Production profile
cat > service-prod.properties << 'EOF'
logging.level.root=WARN
spring.jpa.show-sql=false
EOF
```

Activate profile when starting service:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Custom Load Balancing

Modify `client/src/main/java/.../ClientApplication.java`:

```java
@Bean
public ReactorLoadBalancer<ServiceInstance> customLoadBalancer(
        Environment environment,
        LoadBalancerClientFactory loadBalancerClientFactory) {
    String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
    return new RandomLoadBalancer(
        loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
        name
    );
}
```

### Gateway Route Configuration (YAML)

Alternative to Java configuration in `client/src/main/resources/application.yml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: service-route
          uri: lb://service
          predicates:
            - Path=/api/**
          filters:
            - RewritePath=/api/(?<segment>.*), /${segment}
```

## Monitoring and Debugging

### Actuator Endpoints

Each service exposes actuator endpoints:

```bash
# Health check
curl http://localhost:{port}/actuator/health

# Environment properties
curl http://localhost:{port}/actuator/env

# Beans
curl http://localhost:{port}/actuator/beans

# Service instances (on gateway)
curl http://localhost:8081/actuator/gateway/routes
```

### Eureka Instance Details

```bash
# Get specific service instances
curl http://localhost:8761/eureka/apps/SERVICE

# Get instance by ID
curl http://localhost:8761/eureka/apps/SERVICE/{instanceId}
```

### Debug Logging

Add to configuration for detailed logs:

```properties
logging.level.org.springframework.cloud.config=DEBUG
logging.level.com.netflix.discovery=DEBUG
logging.level.org.springframework.cloud.gateway=TRACE
logging.level.org.springframework.cloud.loadbalancer=DEBUG
```

## Troubleshooting

### "No instances available" Error

1. Check Eureka dashboard for registered services
2. Verify service name matches in gateway configuration
3. Ensure service has fully started before gateway

### Configuration Not Loading

1. Verify Config Server is running: `curl http://localhost:8888/actuator/health`
2. Check application name matches config file name
3. Verify Git repository is accessible

### Gateway Not Routing

1. Check gateway routes: `curl http://localhost:8081/actuator/gateway/routes`
2. Verify load balancer can find instances
3. Check for CORS issues if calling from browser

#!/bin/bash
# Spring Cloud Microservices Startup Script (Mac/Linux)
# Starts all services in the correct order with delays

echo "========================================"
echo "Spring Cloud Microservices Startup"
echo "========================================"
echo

# Check if Maven is available
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven and try again"
    exit 1
fi

# Get script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

echo "Step 1: Starting Config Server (port 8888)..."
echo "----------------------------------------"
cd "$SCRIPT_DIR/config-server"
mvn spring-boot:run &
CONFIG_PID=$!

echo "Waiting 15 seconds for Config Server to start..."
sleep 15

echo
echo "Step 2: Starting Eureka Server (port 8761)..."
echo "----------------------------------------"
cd "$SCRIPT_DIR/eureka-server"
mvn spring-boot:run &
EUREKA_PID=$!

echo "Waiting 15 seconds for Eureka Server to start..."
sleep 15

echo
echo "Step 3: Starting Service Instance 1 (random port)..."
echo "----------------------------------------"
cd "$SCRIPT_DIR/service"
mvn spring-boot:run &
SERVICE1_PID=$!

echo "Waiting 10 seconds..."
sleep 10

echo
echo "Step 4: Starting Service Instance 2 (random port)..."
echo "----------------------------------------"
cd "$SCRIPT_DIR/service"
mvn spring-boot:run &
SERVICE2_PID=$!

echo "Waiting 10 seconds..."
sleep 10

echo
echo "Step 5: Starting Client Gateway (port 8081)..."
echo "----------------------------------------"
cd "$SCRIPT_DIR/client"
mvn spring-boot:run &
CLIENT_PID=$!

echo
echo "========================================"
echo "All services started!"
echo "========================================"
echo
echo "Service URLs:"
echo "  - Config Server:    http://localhost:8888"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - Gateway API:      http://localhost:8081/api/hello"
echo
echo "Test load balancing:"
echo "  for i in {1..10}; do curl http://localhost:8081/api/hello; echo; done"
echo
echo "Process IDs:"
echo "  Config Server: $CONFIG_PID"
echo "  Eureka Server: $EUREKA_PID"
echo "  Service 1:     $SERVICE1_PID"
echo "  Service 2:     $SERVICE2_PID"
echo "  Gateway:       $CLIENT_PID"
echo
echo "To stop all services: kill $CONFIG_PID $EUREKA_PID $SERVICE1_PID $SERVICE2_PID $CLIENT_PID"
echo

# Wait for all background processes
wait

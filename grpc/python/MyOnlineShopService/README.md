## Setup Instructions

### Key Features

**Service-to-service communication**: Order Service calls User Service via gRPC

**Docker networking**: Services communicate through a shared network

**REST gateway**: External clients use REST while services use gRPC internally

**Proto definitions**: Strongly-typed contracts between services



### Build and run:
```
docker-compose up --build
```


### Test the API:
```
# Create a user
curl -X POST http://localhost:8000/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Charlie","email":"charlie@example.com"}'

# Get a user
curl http://localhost:8000/users/1

# Create an order
curl -X POST http://localhost:8000/orders \
  -H "Content-Type: application/json" \
  -d '{"user_id":1,"product":"Laptop","quantity":2}'

# Get an order
curl http://localhost:8000/orders/1
```
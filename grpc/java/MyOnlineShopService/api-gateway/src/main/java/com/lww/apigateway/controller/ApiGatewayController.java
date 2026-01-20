package com.lww.gateway.controller;

import com.lww.grpc.user.*;
import com.lww.grpc.order.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiGatewayController {
    
    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceStub;
    
    @GrpcClient("order-service")
    private OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub;
    
    @GetMapping("/users/{userId}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable int userId) {
        UserRequest request = UserRequest.newBuilder()
            .setUserId(userId)
            .build();
        
        UserResponse response = userServiceStub.getUser(request);
        
        if (response.getSuccess()) {
            Map<String, Object> result = new HashMap<>();
            result.put("id", response.getUser().getId());
            result.put("name", response.getUser().getName());
            result.put("email", response.getUser().getEmail());
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> error = new HashMap<>();
            error.put("error", response.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, String> userRequest) {
        CreateUserRequest request = CreateUserRequest.newBuilder()
            .setName(userRequest.get("name"))
            .setEmail(userRequest.get("email"))
            .build();
        
        UserResponse response = userServiceStub.createUser(request);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", response.getUser().getId());
        result.put("name", response.getUser().getName());
        result.put("email", response.getUser().getEmail());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> orderRequest) {
        CreateOrderRequest request = CreateOrderRequest.newBuilder()
            .setUserId((Integer) orderRequest.get("user_id"))
            .setProduct((String) orderRequest.get("product"))
            .setQuantity((Integer) orderRequest.get("quantity"))
            .build();
        
        OrderResponse response = orderServiceStub.createOrder(request);
        
        if (response.getSuccess()) {
            Map<String, Object> result = new HashMap<>();
            result.put("id", response.getOrder().getId());
            result.put("user_id", response.getOrder().getUserId());
            result.put("product", response.getOrder().getProduct());
            result.put("quantity", response.getOrder().getQuantity());
            result.put("status", response.getOrder().getStatus());
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } else {
            Map<String, Object> error = new HashMap<>();
            error.put("error", response.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable int orderId) {
        OrderRequest request = OrderRequest.newBuilder()
            .setOrderId(orderId)
            .build();
        
        OrderResponse response = orderServiceStub.getOrder(request);
        
        if (response.getSuccess()) {
            Map<String, Object> result = new HashMap<>();
            result.put("id", response.getOrder().getId());
            result.put("user_id", response.getOrder().getUserId());
            result.put("product", response.getOrder().getProduct());
            result.put("quantity", response.getOrder().getQuantity());
            result.put("status", response.getOrder().getStatus());
            return ResponseEntity.ok(result);
        } else {
            Map<String, Object> error = new HashMap<>();
            error.put("error", response.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}
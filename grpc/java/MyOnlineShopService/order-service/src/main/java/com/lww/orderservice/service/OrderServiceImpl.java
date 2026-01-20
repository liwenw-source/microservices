package com.lww.orderservice.service;

import com.lww.grpc.order.*;
import com.lww.grpc.user.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Value;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@GrpcService
public class OrderServiceImpl extends OrderServiceGrpc.OrderServiceImplBase {
    
    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceStub;
    
    private final Map<Integer, Order> orders = new ConcurrentHashMap<>();
    private final AtomicInteger orderIdCounter = new AtomicInteger(1);
    
    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<OrderResponse> responseObserver) {
        // Verify user exists
        UserRequest userRequest = UserRequest.newBuilder()
            .setUserId(request.getUserId())
            .build();
        
        UserResponse userResponse = userServiceStub.getUser(userRequest);
        
        if (!userResponse.getSuccess()) {
            OrderResponse response = OrderResponse.newBuilder()
                .setSuccess(false)
                .setMessage("User not found")
                .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            return;
        }
        
        // Create order
        int orderId = orderIdCounter.getAndIncrement();
        
        Order order = Order.newBuilder()
            .setId(orderId)
            .setUserId(request.getUserId())
            .setProduct(request.getProduct())
            .setQuantity(request.getQuantity())
            .setStatus("CREATED")
            .build();
        
        orders.put(orderId, order);
        
        OrderResponse response = OrderResponse.newBuilder()
            .setOrder(order)
            .setSuccess(true)
            .setMessage("Order created successfully")
            .build();
        
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
    
    @Override
    public void getOrder(OrderRequest request, StreamObserver<OrderResponse> responseObserver) {
        Order order = orders.get(request.getOrderId());
        
        if (order != null) {
            OrderResponse response = OrderResponse.newBuilder()
                .setOrder(order)
                .setSuccess(true)
                .build();
            responseObserver.onNext(response);
        } else {
            OrderResponse response = OrderResponse.newBuilder()
                .setSuccess(false)
                .setMessage("Order not found")
                .build();
            responseObserver.onNext(response);
        }
        responseObserver.onCompleted();
    }
}
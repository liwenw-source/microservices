package com.lww.userservice.service;

import com.lww.grpc.user.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@GrpcService
public class UserServiceImpl extends UserServiceGrpc.UserServiceImplBase {
    
    private final Map<Integer, User> users = new ConcurrentHashMap<>();
    private final AtomicInteger userIdCounter = new AtomicInteger(1);
    
    public UserServiceImpl() {
        // Initialize with some sample data
        users.put(1, User.newBuilder()
            .setId(1)
            .setName("Alice")
            .setEmail("alice@example.com")
            .build());
        users.put(2, User.newBuilder()
            .setId(2)
            .setName("Bob")
            .setEmail("bob@example.com")
            .build());
        userIdCounter.set(3);
    }
    
    @Override
    public void getUser(UserRequest request, StreamObserver<UserResponse> responseObserver) {
        User user = users.get(request.getUserId());
        
        if (user != null) {
            UserResponse response = UserResponse.newBuilder()
                .setUser(user)
                .setSuccess(true)
                .build();
            responseObserver.onNext(response);
        } else {
            UserResponse response = UserResponse.newBuilder()
                .setSuccess(false)
                .setMessage("User not found")
                .build();
            responseObserver.onNext(response);
        }
        responseObserver.onCompleted();
    }
    
    @Override
    public void createUser(CreateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        int userId = userIdCounter.getAndIncrement();
        
        User user = User.newBuilder()
            .setId(userId)
            .setName(request.getName())
            .setEmail(request.getEmail())
            .build();
        
        users.put(userId, user);
        
        UserResponse response = UserResponse.newBuilder()
            .setUser(user)
            .setSuccess(true)
            .setMessage("User created successfully")
            .build();
        
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
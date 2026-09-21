package com.hydroguard.backend.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class DeviceStatusResponseTracker {

    private final ConcurrentMap<String, CompletableFuture<Boolean>> pendingRequests =
            new ConcurrentHashMap<>();

    public CompletableFuture<Boolean> createRequest(String deviceUniqueIdentifier) {

        CompletableFuture<Boolean> future = new CompletableFuture<>();

        pendingRequests.put(deviceUniqueIdentifier, future);

        return future;
    }

    public void completeRequest(
            String deviceUniqueIdentifier,
            boolean online
    ) {

        CompletableFuture<Boolean> future =
                pendingRequests.remove(deviceUniqueIdentifier);

        if (future != null) {
            future.complete(online);
        }
    }

    public void removeRequest(String deviceUniqueIdentifier) {
        pendingRequests.remove(deviceUniqueIdentifier);
    }
}
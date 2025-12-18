package com.gd.microservices.service;

import com.gd.microservices.model.AvailabilityRequest;
import com.gd.microservices.model.ProductAvailability;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@FeignClient(name = "inventory-service",
        url = "${client.inventory.url}",
        fallback = InventoryFallback.class
)
public interface InventoryClient {

    @PostMapping("${client.inventory.getAvailabilityUrl}")
    @CircuitBreaker(name = "inventory-service-cb")
    List<ProductAvailability> getAvailability(@RequestBody AvailabilityRequest request);
}

@Component
class InventoryFallback implements InventoryClient {

    @Override
    public List<ProductAvailability> getAvailability(AvailabilityRequest request) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Inventory service is temporarily unavailable."
        );
    }
}
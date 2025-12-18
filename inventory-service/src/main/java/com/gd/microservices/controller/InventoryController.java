package com.gd.microservices.controller;

import com.gd.microservices.model.AvailabilityRequest;
import com.gd.microservices.model.ProductAvailability;
import com.gd.microservices.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    @PostMapping(
            path = "/availability",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ProductAvailability>> getAvailability(@RequestBody AvailabilityRequest request) throws InterruptedException {
        List<ProductAvailability> result = service.getAvailabilityByUniqIds(request.getUniqIds());
        return ResponseEntity.ok(result);
    }
}
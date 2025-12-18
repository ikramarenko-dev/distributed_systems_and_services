package com.gd.microservices.service;

import com.gd.microservices.model.ProductAvailability;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final CatalogClient catalogClient;
    private final Map<String, ProductAvailability> availabilityMap = new HashMap<>();

    @PostConstruct
    public void init() {
        List<String> productIds = catalogClient.getAllProductsIds();
        Random random = new Random();

        for (String id : productIds) {
            availabilityMap.put(id, new ProductAvailability(id, random.nextBoolean()));
        }
    }

    public List<ProductAvailability> getAvailabilityByUniqIds(List<String> uniqIds) {
        return uniqIds.stream()
                .map(availabilityMap::get)
                .filter(Objects::nonNull)
                .toList();
    }
}
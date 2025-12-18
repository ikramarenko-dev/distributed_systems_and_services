package com.gd.microservices.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(
        name = "catalog-service",
        url = "${catalog.service.url}"
)
public interface CatalogClient {

    @GetMapping("${catalog.service.getProductsIdsUrl}")
    List<String> getAllProductsIds();
}

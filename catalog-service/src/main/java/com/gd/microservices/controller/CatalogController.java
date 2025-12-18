package com.gd.microservices.controller;

import com.gd.microservices.model.ProductDto;
import com.gd.microservices.service.CatalogServiceLayer;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/catalog")
@AllArgsConstructor
public class CatalogController {

    private final CatalogServiceLayer service;

    @GetMapping(
            path = "/product/by-uniqid/{uniqId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ProductDto> getByUniqId(@PathVariable String uniqId) throws InterruptedException {
        return service.getByUniqId(uniqId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(
            path = "/product/by-sku/{sku}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ProductDto>> getBySku(@PathVariable String sku) throws InterruptedException {
        List<ProductDto> products = service.getBySku(sku);
        return ResponseEntity.ok(products);
    }

    @GetMapping(
            path = "/products",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ProductDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping(
            path = "/products-ids",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<String>> getAllIds() {
        return ResponseEntity.ok(service.getAllIds());
    }
}


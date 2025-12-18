package com.gd.microservices.controller;

import com.gd.microservices.model.ProductDto;
import com.gd.microservices.service.ProductService;
import com.gd.microservices.utils.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;
    private final ProductMapper mapper;

    @GetMapping(
            path = "/by-uniqid/{uniqId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ProductDto> getProductByUniqId(@PathVariable String uniqId) {
        return service.getProductByUniqId(uniqId)
                .map(mapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping(
            path = "/by-sku/{sku}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ProductDto>> getProductsBySku(@PathVariable String sku) {
        List<ProductDto> result = service.getProductsBySku(sku).stream()
                .map(mapper::toDto)
                .toList();
        return ResponseEntity.ok(result);
    }
}

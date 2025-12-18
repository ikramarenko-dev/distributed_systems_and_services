package com.gd.microservices.service;

import com.gd.microservices.model.ProductDto;
import com.gd.microservices.mapper.ProductMapper;
import com.gd.microservices.repository.CatalogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CatalogServiceLayer {

    private final CatalogRepository repository;

    public Optional<ProductDto> getByUniqId(String uniqId) {
        return repository.findById(uniqId)
                .map(ProductMapper::toDto);
    }

    public List<ProductDto> getBySku(String sku) {
        return repository.findBySku(sku).stream()
                .map(ProductMapper::toDto)
                .toList();
    }

    public List<ProductDto> getAll() {
        return repository.findAll().stream()
                .map(ProductMapper::toDto)
                .toList();
    }

    public List<String> getAllIds() {
        return repository.findAllIds();
    }
}

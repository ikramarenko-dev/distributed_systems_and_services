package com.gd.microservices.utils;

import com.gd.microservices.model.Product;
import com.gd.microservices.model.ProductDto;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDto toDto(Product product) {
        if (product == null) return null;

        ProductDto dto = new ProductDto();
        dto.setUniqId(product.getUniqId());
        dto.setSku(product.getSku());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockCount(product.getStockCount());
        return dto;
    }
}
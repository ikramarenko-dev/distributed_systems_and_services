package com.gd.microservices.mapper;

import com.gd.microservices.model.ProductDto;
import com.gd.microservices.model.Product;

public abstract class ProductMapper {

    public static ProductDto toDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setUniqId(product.getUniqId());
        dto.setSku(product.getSku());
        dto.setNameTitle(product.getNameTitle());
        dto.setDescription(product.getDescription());
        dto.setListPrice(product.getListPrice());
        dto.setSalePrice(product.getSalePrice());
        dto.setCategory(product.getCategory());
        dto.setCategoryTree(product.getCategoryTree());
        dto.setAverageProductRating(product.getAverageProductRating());
        dto.setProductUrl(product.getProductUrl());
        dto.setProductImageUrls(product.getProductImageUrls());
        dto.setBrand(product.getBrand());
        dto.setTotalNumberReviews(product.getTotalNumberReviews());
        return dto;
    }

    public static Product toEntity(ProductDto productDto) {
        Product product = new Product();
        product.setUniqId(productDto.getUniqId());
        product.setSku(productDto.getSku());
        product.setNameTitle(productDto.getNameTitle());
        product.setDescription(productDto.getDescription());
        product.setListPrice(productDto.getListPrice());
        product.setSalePrice(productDto.getSalePrice());
        product.setCategory(productDto.getCategory());
        product.setCategoryTree(productDto.getCategoryTree());
        product.setAverageProductRating(productDto.getAverageProductRating());
        product.setProductUrl(productDto.getProductUrl());
        product.setProductImageUrls(productDto.getProductImageUrls());
        product.setBrand(productDto.getBrand());
        product.setTotalNumberReviews(productDto.getTotalNumberReviews());
        return product;
    }
}
package com.gd.microservices.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    private String uniqId;
    private String sku;
    private String nameTitle;
    @Column(length = 2500)
    private String description;
    private BigDecimal listPrice;
    private BigDecimal salePrice;
    private String category;
    @Column(length = 1000)
    private String categoryTree;
    private String averageProductRating;
    @Column(name = "product_url", length = 1024)
    private String productUrl;
    @Column(length = 2500)
    private String productImageUrls;
    private String brand;
    private Integer totalNumberReviews;
}
package com.gd.microservices.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CatalogProduct {

    private String uniqId;
    private String sku;
    private String name;
    private String description;
    private double price;
}

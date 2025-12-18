package com.gd.microservices.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private String uniqId;
    private String sku;
    private String name;
    private String description;
    private double price;
    private int stockCount;
}

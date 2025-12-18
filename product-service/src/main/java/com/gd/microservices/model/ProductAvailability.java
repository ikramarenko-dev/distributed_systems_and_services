package com.gd.microservices.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductAvailability {

    private String uniqId;
    private boolean available;
    private int stockCount;
}

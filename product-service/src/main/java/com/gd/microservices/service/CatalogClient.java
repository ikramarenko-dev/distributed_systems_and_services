package com.gd.microservices.service;

import com.gd.microservices.model.CatalogProduct;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "catalog-service", url = "${client.catalog.url}")
public interface CatalogClient {

    @GetMapping("${client.catalog.getByUniqIdUrl}")
    CatalogProduct getProductByUniqId(@PathVariable("uniqId") String uniqId);

    @GetMapping("${client.catalog.getBySkuUrl}")
    List<CatalogProduct> getProductsBySku(@PathVariable("sku") String sku);
}
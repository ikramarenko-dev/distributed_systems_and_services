package com.gd.microservices.repository;

import com.gd.microservices.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CatalogRepository extends JpaRepository<Product, String> {

    List<Product> findBySku(String sku);

    @Query(value = "SELECT uniq_id FROM products", nativeQuery = true)
    List<String> findAllIds();
}
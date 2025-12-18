package com.gd.microservices.service;

import com.gd.microservices.model.AvailabilityRequest;
import com.gd.microservices.model.CatalogProduct;
import com.gd.microservices.model.Product;
import com.gd.microservices.model.ProductAvailability;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CatalogClient catalogClient;
    private final InventoryClient inventoryClient;

    public Optional<Product> getProductByUniqId(String uniqId) {
        CatalogProduct catalogProduct;
        try {
            catalogProduct = catalogClient.getProductByUniqId(uniqId);
            if (catalogProduct == null) {
                return Optional.empty();
            }
        } catch (Exception e) {
            return Optional.empty();
        }

        List<ProductAvailability> availabilityList =
                inventoryClient.getAvailability(new AvailabilityRequest(List.of(uniqId)));

        boolean isAvailable = availabilityList.stream()
                .anyMatch(a -> a.getUniqId().equals(uniqId) && a.isAvailable());

        if (!isAvailable) return Optional.empty();

        int stockCount = availabilityList.stream()
                .filter(a -> a.getUniqId().equals(uniqId))
                .map(ProductAvailability::getStockCount)
                .findFirst().orElse(0);

        return Optional.of(new Product(
                catalogProduct.getUniqId(),
                catalogProduct.getSku(),
                catalogProduct.getName(),
                catalogProduct.getDescription(),
                catalogProduct.getPrice(),
                stockCount
        ));
    }

    public List<Product> getProductsBySku(String sku) {
        List<CatalogProduct> catalogProducts = catalogClient.getProductsBySku(sku);
        if (catalogProducts == null || catalogProducts.isEmpty()) {
            return List.of();
        }

        List<String> uniqIds = catalogProducts.stream()
                .map(CatalogProduct::getUniqId)
                .toList();

        List<ProductAvailability> availabilityList =
                inventoryClient.getAvailability(new AvailabilityRequest(uniqIds));

        Set<String> availableUniqIds = availabilityList.stream()
                .filter(ProductAvailability::isAvailable)
                .map(ProductAvailability::getUniqId)
                .collect(Collectors.toSet());

        return catalogProducts.stream()
                .filter(p -> availableUniqIds.contains(p.getUniqId()))
                .map(p -> {
                    int stock = availabilityList.stream()
                            .filter(a -> a.getUniqId().equals(p.getUniqId()))
                            .map(ProductAvailability::getStockCount)
                            .findFirst().orElse(0);
                    return new Product(
                            p.getUniqId(),
                            p.getSku(),
                            p.getName(),
                            p.getDescription(),
                            p.getPrice(),
                            stock
                    );
                })
                .toList();
    }
}

package com.gd.microservices.service;

import com.gd.microservices.model.AvailabilityRequest;
import com.gd.microservices.model.CatalogProduct;
import com.gd.microservices.model.Product;
import com.gd.microservices.model.ProductAvailability;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private CatalogClient catalogClient;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private ProductService service;

    @Test
    void getProductByUniqId_shouldReturnProduct_whenAvailable() {
        String uniqId = "u1";

        CatalogProduct catalogProduct = new CatalogProduct(uniqId, "sku1", "Product1", "desc", 99.9);
        List<ProductAvailability> availability = List.of(
                new ProductAvailability(uniqId, true, 10)
        );

        when(catalogClient.getProductByUniqId(uniqId)).thenReturn(catalogProduct);
        when(inventoryClient.getAvailability(any(AvailabilityRequest.class))).thenReturn(availability);

        Optional<Product> result = service.getProductByUniqId(uniqId);

        assertTrue(result.isPresent());
        assertEquals(uniqId, result.get().getUniqId());
        assertEquals(10, result.get().getStockCount());
        verify(catalogClient).getProductByUniqId(uniqId);
        verify(inventoryClient).getAvailability(any(AvailabilityRequest.class));
    }

    @Test
    void getProductByUniqId_shouldReturnEmpty_whenProductNotFound() {
        when(catalogClient.getProductByUniqId("x")).thenReturn(null);

        Optional<Product> result = service.getProductByUniqId("x");

        assertTrue(result.isEmpty());
        verifyNoInteractions(inventoryClient);
    }

    @Test
    void getProductByUniqId_shouldReturnEmpty_whenNotAvailable() {
        String uniqId = "u2";
        CatalogProduct catalogProduct = new CatalogProduct(uniqId, "sku2", "Name", "Desc", 20.0);
        List<ProductAvailability> availability = List.of(
                new ProductAvailability(uniqId, false, 0)
        );

        when(catalogClient.getProductByUniqId(uniqId)).thenReturn(catalogProduct);
        when(inventoryClient.getAvailability(any())).thenReturn(availability);

        Optional<Product> result = service.getProductByUniqId(uniqId);

        assertTrue(result.isEmpty());
    }

    @Test
    void getProductsBySku_shouldReturnOnlyAvailableProducts() {
        String sku = "sku1";

        List<CatalogProduct> catalogProducts = List.of(
                new CatalogProduct("u1", sku, "Prod1", "Desc1", 10.0),
                new CatalogProduct("u2", sku, "Prod2", "Desc2", 20.0)
        );

        List<ProductAvailability> availability = List.of(
                new ProductAvailability("u1", true, 5),
                new ProductAvailability("u2", false, 0)
        );

        when(catalogClient.getProductsBySku(sku)).thenReturn(catalogProducts);
        when(inventoryClient.getAvailability(any())).thenReturn(availability);

        List<Product> result = service.getProductsBySku(sku);

        assertEquals(1, result.size());
        assertEquals("u1", result.get(0).getUniqId());
        assertEquals(5, result.get(0).getStockCount());
    }

    @Test
    void getProductsBySku_shouldReturnEmpty_whenCatalogEmpty() {
        when(catalogClient.getProductsBySku("sku")).thenReturn(List.of());

        List<Product> result = service.getProductsBySku("sku");

        assertTrue(result.isEmpty());
        verifyNoInteractions(inventoryClient);
    }

    @Test
    void getProductsBySku_shouldReturnEmpty_whenCatalogNull() {
        when(catalogClient.getProductsBySku("sku")).thenReturn(null);

        List<Product> result = service.getProductsBySku("sku");

        assertTrue(result.isEmpty());
        verifyNoInteractions(inventoryClient);
    }
}
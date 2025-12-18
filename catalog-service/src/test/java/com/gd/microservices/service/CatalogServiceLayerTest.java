package com.gd.microservices.service;

import static org.junit.jupiter.api.Assertions.*;

import com.gd.microservices.model.Product;
import com.gd.microservices.model.ProductDto;
import com.gd.microservices.repository.CatalogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CatalogServiceLayerTest {

    @Mock
    private CatalogRepository repository;

    @InjectMocks
    private CatalogServiceLayer service;

    @Test
    void getByUniqId_shouldReturnProductDto_whenFound() {
        Product product = new Product();
        product.setUniqId("123");
        product.setSku("sku1");
        when(repository.findById("123")).thenReturn(Optional.of(product));

        Optional<ProductDto> result = service.getByUniqId("123");

        assertTrue(result.isPresent());
        assertEquals("123", result.get().getUniqId());
        verify(repository).findById("123");
    }

    @Test
    void getByUniqId_shouldReturnEmpty_whenNotFound() {
        when(repository.findById("999")).thenReturn(Optional.empty());

        Optional<ProductDto> result = service.getByUniqId("999");

        assertTrue(result.isEmpty());
    }

    @Test
    void getBySku_shouldReturnListOfDtos() {
        Product p1 = new Product();
        p1.setSku("skuX");
        when(repository.findBySku("skuX")).thenReturn(List.of(p1));

        List<ProductDto> result = service.getBySku("skuX");

        assertEquals(1, result.size());
        verify(repository).findBySku("skuX");
    }

    @Test
    void getAll_shouldReturnListOfDtos() {
        when(repository.findAll()).thenReturn(List.of(new Product(), new Product()));

        List<ProductDto> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository).findAll();
    }

    @Test
    void getAllIds_shouldReturnListOfIds() {
        when(repository.findAllIds()).thenReturn(List.of("id1", "id2"));

        List<String> ids = service.getAllIds();

        assertEquals(List.of("id1", "id2"), ids);
        verify(repository).findAllIds();
    }
}
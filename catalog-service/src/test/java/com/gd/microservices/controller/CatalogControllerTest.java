package com.gd.microservices.controller;

import com.gd.microservices.model.ProductDto;
import com.gd.microservices.service.CatalogServiceLayer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogController.class)
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CatalogServiceLayer service;

    @Test
    void getByUniqId_shouldReturnProduct_whenFound() throws Exception {
        ProductDto dto = new ProductDto();
        dto.setUniqId("123");
        when(service.getByUniqId("123")).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/v1/catalog/product/by-uniqid/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uniqId").value("123"));
    }

    @Test
    void getByUniqId_shouldReturn404_whenNotFound() throws Exception {
        when(service.getByUniqId("999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/v1/catalog/product/by-uniqid/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getBySku_shouldReturnListOfProducts() throws Exception {
        when(service.getBySku("skuA")).thenReturn(List.of(new ProductDto("1", "skuA", null, null, null, null, null, null, null, null, null, null, null)));

        mockMvc.perform(get("/v1/catalog/product/by-sku/skuA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("skuA"));
    }

    @Test
    void getAll_shouldReturnAllProducts() throws Exception {
        when(service.getAll()).thenReturn(List.of(new ProductDto("1", "sku", null, null, null, null, null, null, null, null, null, null, null)));

        mockMvc.perform(get("/v1/catalog/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].uniqId").value("1"));
    }

    @Test
    void getAllIds_shouldReturnAllIds() throws Exception {
        when(service.getAllIds()).thenReturn(List.of("1", "2", "3"));

        mockMvc.perform(get("/v1/catalog/products-ids"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }
}
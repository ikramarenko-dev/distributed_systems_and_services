package com.gd.microservices.controller;

import com.gd.microservices.model.Product;
import com.gd.microservices.model.ProductDto;
import com.gd.microservices.service.ProductService;
import com.gd.microservices.utils.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService service;

    @MockBean
    private ProductMapper mapper;

    @Test
    void getProductByUniqId_shouldReturnOk() throws Exception {
        Product product = new Product("u1", "sku1", "Name", "Desc", 10.0, 5);
        ProductDto dto = new ProductDto("u1", "sku1", "Name", "Desc", 10.0, 5);

        when(service.getProductByUniqId("u1")).thenReturn(Optional.of(product));
        when(mapper.toDto(product)).thenReturn(dto);

        mockMvc.perform(get("/v1/product/by-uniqid/u1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uniqId").value("u1"))
                .andExpect(jsonPath("$.stockCount").value(5));
    }

    @Test
    void getProductByUniqId_shouldReturnNotFound() throws Exception {
        when(service.getProductByUniqId("x")).thenReturn(Optional.empty());

        mockMvc.perform(get("/v1/product/by-uniqid/x"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProductsBySku_shouldReturnOk() throws Exception {
        String sku = "sku1";

        Product product1 = new Product("u1", sku, "Name1", "Desc1", 10.0, 5);
        Product product2 = new Product("u2", sku, "Name2", "Desc2", 20.0, 2);
        ProductDto dto1 = new ProductDto("u1", sku, "Name1", "Desc1", 10.0, 5);
        ProductDto dto2 = new ProductDto("u2", sku, "Name2", "Desc2", 20.0, 2);

        when(service.getProductsBySku(sku)).thenReturn(List.of(product1, product2));
        when(mapper.toDto(product1)).thenReturn(dto1);
        when(mapper.toDto(product2)).thenReturn(dto2);

        mockMvc.perform(get("/v1/product/by-sku/sku1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].uniqId").value("u1"))
                .andExpect(jsonPath("$[1].uniqId").value("u2"));
    }

    @Test
    void getProductsBySku_shouldReturnEmptyList() throws Exception {
        when(service.getProductsBySku("skuX")).thenReturn(List.of());

        mockMvc.perform(get("/v1/product/by-sku/skuX"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
package com.gd.microservices.controller;

import com.gd.microservices.model.ProductAvailability;
import com.gd.microservices.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService service;

    @Test
    void getAvailability_shouldReturnListOfAvailabilities() throws Exception {
        // given
        List<ProductAvailability> mockResult = List.of(
                new ProductAvailability("p1", true),
                new ProductAvailability("p2", false)
        );
        when(service.getAvailabilityByUniqIds(List.of("p1", "p2"))).thenReturn(mockResult);

        String jsonBody = """
                {
                  "uniqIds": ["p1", "p2"]
                }
                """;

        // when + then
        mockMvc.perform(post("/v1/inventory/availability")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].uniqId").value("p1"))
                .andExpect(jsonPath("$[0].available").value(true))
                .andExpect(jsonPath("$[1].uniqId").value("p2"))
                .andExpect(jsonPath("$[1].available").value(false));
    }
}
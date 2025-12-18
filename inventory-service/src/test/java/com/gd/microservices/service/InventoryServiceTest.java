package com.gd.microservices.service;

import com.gd.microservices.model.ProductAvailability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private InventoryService service;

    @BeforeEach
    void setup() {
        when(catalogClient.getAllProductsIds()).thenReturn(List.of("p1", "p2", "p3"));
        service.init();
    }

    @Test
    void init_shouldFillAvailabilityMap() {
        // given from setup()
        // when
        List<ProductAvailability> all = service.getAvailabilityByUniqIds(List.of("p1", "p2", "p3"));
        // then
        assertEquals(3, all.size());
        verify(catalogClient).getAllProductsIds();
    }

    @Test
    void getAvailabilityByUniqIds_shouldReturnExistingOnesOnly() {
        // given
        List<String> input = List.of("p1", "missing");
        // when
        List<ProductAvailability> result = service.getAvailabilityByUniqIds(input);
        // then
        assertEquals(1, result.size());
        assertEquals("p1", result.get(0).getUniqId());
    }

    @Test
    void getAvailabilityByUniqIds_shouldReturnEmpty_whenNoMatches() {
        List<ProductAvailability> result = service.getAvailabilityByUniqIds(List.of("none1", "none2"));
        assertTrue(result.isEmpty());
    }
}
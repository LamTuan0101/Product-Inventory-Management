package com.productinventory;

import com.productinventory.dto.response.ProductResponse;
import com.productinventory.entity.Category;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.impl.ProductReadServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductReadServiceTest {

    private ProductRepository productRepository;
    private ProductReadServiceImpl service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        service = new ProductReadServiceImpl(productRepository, new ProductMapper());
    }

    @Test
    void getAllProductsIncludesCategoryInfo() {
        Category wearables = TestData.category(2, "Wearables");
        when(productRepository.findAll()).thenReturn(List.of(
                TestData.product(3, "Smartwatch Z3", "Metal", "149.99", 75, wearables)));

        List<ProductResponse> result = service.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("Smartwatch Z3", result.get(0).getProductName());
        assertEquals("Wearables", result.get(0).getCategory().getCategoryName());
    }

    @Test
    void getProductByIdReturnsProduct() {
        Category books = TestData.category(4, "Books");
        when(productRepository.findById(5)).thenReturn(Optional.of(
                TestData.product(5, "Artificial Intelligence 101", "Paper", "29.99", 200, books)));

        ProductResponse result = service.getProductById(5);

        assertEquals(5, result.getProductId());
    }

    @Test
    void getProductByIdThrowsWhenMissing() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getProductById(999));
    }
}

package com.productinventory;

import com.productinventory.dto.request.ProductRequest;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.CategoryRepository;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.impl.ProductWriteServiceImpl;
import com.productinventory.validation.ProductValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductWriteServiceTest {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private ProductWriteServiceImpl service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        service = new ProductWriteServiceImpl(
                productRepository, categoryRepository,
                new ProductMapper(), new ProductValidator());

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private ProductRequest request(String name, int categoryId) {
        ProductRequest request = new ProductRequest();
        request.setProductName(name);
        request.setPrice(new BigDecimal("149.99"));
        request.setQuantity(30);
        request.setCategoryId(categoryId);
        return request;
    }

    @Test
    void createGeneratesNextIdAndLinksCategory() {
        when(productRepository.findMaxProductId()).thenReturn(10);
        when(categoryRepository.findById(2))
                .thenReturn(Optional.of(TestData.category(2, "Wearables")));

        ProductResponse response = service.createProduct(request("SmartWatch Z3", 2));

        assertEquals(11, response.getProductId());
        assertEquals("SmartWatch Z3", response.getProductName());
        assertEquals("Wearables", response.getCategory().getCategoryName());
    }

    @Test
    void createInEmptyTableStartsAtOne() {
        when(productRepository.findMaxProductId()).thenReturn(0);
        when(categoryRepository.findById(2))
                .thenReturn(Optional.of(TestData.category(2, "Wearables")));

        ProductResponse response = service.createProduct(request("SmartWatch Z3", 2));

        assertEquals(1, response.getProductId());
    }

    @Test
    void createWithUnknownCategoryIsBadRequest() {
        when(productRepository.findMaxProductId()).thenReturn(10);
        when(categoryRepository.findById(99)).thenReturn(Optional.empty());

        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> service.createProduct(request("SmartWatch Z3", 99)));

        assertTrue(ex.getMessage().contains("Category not found"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void createWithInvalidNameIsBadRequest() {
        assertThrows(InvalidInputException.class,
                () -> service.createProduct(request("smartwatch", 2)));
    }

    @Test
    void updateChangesFieldsOfExistingProduct() {
        Category wearables = TestData.category(2, "Wearables");
        Product existing = TestData.product(3, "Old Name", "Metal", "10", 5, wearables);
        when(productRepository.findById(3)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2)).thenReturn(Optional.of(wearables));

        ProductResponse response = service.updateProduct(3, request("New Name", 2));

        assertEquals(3, response.getProductId());
        assertEquals("New Name", response.getProductName());
        assertEquals(30, response.getQuantity());
    }

    @Test
    void updateMissingProductIsNotFound() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateProduct(999, request("New Name", 2)));
    }
}

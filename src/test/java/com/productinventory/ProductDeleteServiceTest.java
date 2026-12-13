package com.productinventory;

import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.impl.ProductDeleteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductDeleteServiceTest {

    private ProductRepository productRepository;
    private ProductDeleteServiceImpl service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        service = new ProductDeleteServiceImpl(productRepository);
    }

    @Test
    void deleteExistingProduct() {
        Product product = TestData.product(1, "Wireless Earbuds", "Plastic", "199.99", 100, null);
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        service.deleteProduct(1);

        verify(productRepository).delete(product);
    }

    @Test
    void deleteMissingProductThrowsNotFound() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.deleteProduct(999));
        verify(productRepository, never()).delete(org.mockito.ArgumentMatchers.any(Product.class));
    }

    @Test
    void deleteWithInvalidIdThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> service.deleteProduct(0));
    }
}

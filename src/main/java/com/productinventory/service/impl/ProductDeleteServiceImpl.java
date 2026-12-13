package com.productinventory.service.impl;

import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.ProductDeleteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductDeleteServiceImpl implements ProductDeleteService {

    private final ProductRepository productRepository;

    public ProductDeleteServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void deleteProduct(Integer productId) {
        if (productId == null || productId <= 0) {
            throw new InvalidInputException("Product ID must be greater than 0");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found with ID: " + productId));

        productRepository.delete(product);
    }
}
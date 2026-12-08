
package com.productinventory.service.impl;

import com.productinventory.dto.response.ProductResponse;
import com.productinventory.entity.Product;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.ProductReadService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductReadServiceImpl implements ProductReadService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductReadServiceImpl(
            ProductRepository productRepository,
            ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(productMapper::toProductResponse)
                .toList();
    }

    @Override
    public ProductResponse getProductById(Integer productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId
                ));

        return productMapper.toProductResponse(product);
    }
}

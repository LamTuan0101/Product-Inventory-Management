package com.productinventory.service.impl;

import com.productinventory.dto.request.ProductRequest;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.CategoryRepository;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.ProductWriteService;
import com.productinventory.validation.ProductValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductWriteServiceImpl implements ProductWriteService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ProductValidator productValidator;

    public ProductWriteServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductMapper productMapper,
            ProductValidator productValidator) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.productValidator = productValidator;
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        productValidator.validate(request);

        Product product = new Product();
        product.setProductId(productRepository.findMaxProductId() + 1);
        applyRequest(request, product);

        Product savedProduct = productRepository.save(product);
        return productMapper.toProductResponse(savedProduct);
    }

    @Override
    public ProductResponse updateProduct(
            Integer productId,
            ProductRequest request) {

        productValidator.validate(request);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId
                ));

        applyRequest(request, product);

        Product updatedProduct = productRepository.save(product);
        return productMapper.toProductResponse(updatedProduct);
    }

    private void applyRequest(ProductRequest request, Product product) {

        product.setProductName(request.getProductName());
        product.setMaterial(request.getMaterial());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setReleaseDate(request.getReleaseDate());

        if (request.getCategoryId() == null) {
            product.setCategory(null);
        } else {
            // Category sai la loi du lieu dau vao -> 400 (POST/PUT khong khai bao 404 cho category)
            Category category = categoryRepository
                    .findById(request.getCategoryId())
                    .orElseThrow(() -> new InvalidInputException(
                            "Category not found with ID: " + request.getCategoryId()
                    ));

            product.setCategory(category);
        }
    }
}

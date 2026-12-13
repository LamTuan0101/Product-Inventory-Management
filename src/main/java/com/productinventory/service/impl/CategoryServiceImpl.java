package com.productinventory.service.impl;

import com.productinventory.dto.response.CategoryResponse;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.CategoryRepository;
import com.productinventory.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public CategoryServiceImpl(
            CategoryRepository categoryRepository,
            ProductMapper productMapper) {
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(productMapper::toCategoryResponse)
                .toList();
    }
}

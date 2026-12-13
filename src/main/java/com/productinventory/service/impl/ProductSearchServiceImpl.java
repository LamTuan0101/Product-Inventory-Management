package com.productinventory.service.impl;

import com.productinventory.dto.response.ProductSearchResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductSearchRepository;
import com.productinventory.service.ProductSearchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProductSearchServiceImpl implements ProductSearchService {

    private final ProductSearchRepository productSearchRepository;
    private final ProductMapper productMapper;

    public ProductSearchServiceImpl(
            ProductSearchRepository productSearchRepository,
            ProductMapper productMapper) {
        this.productSearchRepository = productSearchRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<ProductSearchResponse> searchProducts(String name, String category) {

        List<Product> products = productSearchRepository
                .searchProducts(normalize(name), normalize(category));

        // Nhom theo category, giu nguyen thu tu (da ORDER BY category, product)
        Map<Integer, ProductSearchResponse> groups = new LinkedHashMap<>();

        for (Product product : products) {
            Category cat = product.getCategory();
            Integer key = cat == null ? null : cat.getCategoryId();

            ProductSearchResponse group = groups.get(key);

            if (group == null) {
                group = new ProductSearchResponse();
                if (cat != null) {
                    group.setCategoryId(cat.getCategoryId());
                    group.setCategoryName(cat.getCategoryName());
                    group.setDescription(cat.getDescription());
                } else {
                    group.setCategoryName("Uncategorized");
                }
                groups.put(key, group);
            }

            group.getProducts().add(productMapper.toProductSummary(product));
        }

        return new ArrayList<>(groups.values());
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return value.trim();
    }
}

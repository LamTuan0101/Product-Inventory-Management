package com.productinventory.service.impl;

import com.productinventory.dto.response.CategoryStatisticsResponse;
import com.productinventory.dto.response.StatisticsResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.mapper.ProductMapper;
import com.productinventory.repository.ProductRepository;
import com.productinventory.service.StatisticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public StatisticsServiceImpl(
            ProductRepository productRepository,
            ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public StatisticsResponse getStatistics(int lowStockThreshold, int top) {

        if (lowStockThreshold < 0) {
            throw new InvalidInputException("lowStockThreshold must be greater than or equal to 0");
        }

        if (top < 1 || top > 50) {
            throw new InvalidInputException("top must be between 1 and 50");
        }

        List<Product> products = productRepository.findAll();

        long totalQuantity = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        Map<Integer, CategoryStatisticsResponse> groups = new LinkedHashMap<>();

        for (Product product : products) {
            int quantity = product.getQuantity() == null ? 0 : product.getQuantity();
            BigDecimal value = valueOf(product);

            totalQuantity += quantity;
            totalValue = totalValue.add(value);

            Category category = product.getCategory();
            Integer key = category == null ? null : category.getCategoryId();

            CategoryStatisticsResponse group = groups.get(key);

            if (group == null) {
                group = new CategoryStatisticsResponse();
                if (category != null) {
                    group.setCategoryId(category.getCategoryId());
                    group.setCategoryName(category.getCategoryName());
                } else {
                    group.setCategoryName("Uncategorized");
                }
                groups.put(key, group);
            }

            group.setProductCount(group.getProductCount() + 1);
            group.setTotalQuantity(group.getTotalQuantity() + quantity);
            group.setTotalValue(group.getTotalValue().add(value));
        }

        List<CategoryStatisticsResponse> byCategory = new ArrayList<>(groups.values());
        byCategory.sort(Comparator.comparing(
                CategoryStatisticsResponse::getCategoryName,
                String.CASE_INSENSITIVE_ORDER));

        List<Product> lowStock = products.stream()
                .filter(p -> p.getQuantity() != null && p.getQuantity() < lowStockThreshold)
                .sorted(Comparator.comparing(Product::getQuantity))
                .toList();

        List<Product> topExpensive = products.stream()
                .filter(p -> p.getPrice() != null)
                .sorted(Comparator.comparing(Product::getPrice).reversed())
                .limit(top)
                .toList();

        StatisticsResponse response = new StatisticsResponse();
        response.setTotalProducts(products.size());
        response.setTotalQuantity(totalQuantity);
        response.setTotalInventoryValue(totalValue);
        response.setLowStockThreshold(lowStockThreshold);
        response.setByCategory(byCategory);
        response.setLowStock(lowStock.stream().map(productMapper::toProductResponse).toList());
        response.setTopExpensive(topExpensive.stream().map(productMapper::toProductResponse).toList());

        return response;
    }

    private BigDecimal valueOf(Product product) {
        if (product.getPrice() == null || product.getQuantity() == null) {
            return BigDecimal.ZERO;
        }

        return product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity()));
    }
}

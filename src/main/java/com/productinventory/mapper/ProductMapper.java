package com.productinventory.mapper;

import com.productinventory.dto.response.CategoryResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.dto.response.ProductSummaryResponse;
import com.productinventory.entity.Category;
import com.productinventory.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toProductResponse(Product product) {

        if (product == null) {
            return null;
        }

        ProductResponse response = new ProductResponse();

        response.setProductId(product.getProductId());
        response.setProductName(product.getProductName());
        response.setMaterial(product.getMaterial());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setReleaseDate(product.getReleaseDate());

        response.setCategory(toCategoryResponse(product.getCategory()));

        return response;
    }

    public ProductSummaryResponse toProductSummary(Product product) {

        ProductSummaryResponse response = new ProductSummaryResponse();

        response.setProductId(product.getProductId());
        response.setProductName(product.getProductName());
        response.setMaterial(product.getMaterial());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setReleaseDate(product.getReleaseDate());

        return response;
    }

    public CategoryResponse toCategoryResponse(Category category) {

        if (category == null) {
            return null;
        }

        CategoryResponse response = new CategoryResponse();

        response.setCategoryId(category.getCategoryId());
        response.setCategoryName(category.getCategoryName());
        response.setDescription(category.getDescription());

        return response;
    }
}

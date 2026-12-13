package com.productinventory.dto.response;

import java.util.ArrayList;
import java.util.List;

/** Mot nhom ket qua search: 1 category + cac san pham thuoc category do. */
public class ProductSearchResponse {

    private Integer categoryId;
    private String categoryName;
    private String description;
    private List<ProductSummaryResponse> products = new ArrayList<>();

    public ProductSearchResponse() {
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ProductSummaryResponse> getProducts() {
        return products;
    }

    public void setProducts(List<ProductSummaryResponse> products) {
        this.products = products;
    }
}

package com.productinventory.dto.request;

import java.math.BigDecimal;

/** Dieu kien loc san pham dung chung cho search, phan trang va export. */
public class ProductFilter {

    private String name;
    private String category;
    private String material;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Boolean inStock;

    public ProductFilter() {
    }

    public ProductFilter(
            String name,
            String category,
            String material,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock) {
        this.name = name;
        this.category = category;
        this.material = material;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.inStock = inStock;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public void setInStock(Boolean inStock) {
        this.inStock = inStock;
    }
}

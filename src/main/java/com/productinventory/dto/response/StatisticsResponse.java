package com.productinventory.dto.response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class StatisticsResponse {

    private long totalProducts;
    private long totalQuantity;
    private BigDecimal totalInventoryValue = BigDecimal.ZERO;
    private int lowStockThreshold;
    private List<CategoryStatisticsResponse> byCategory = new ArrayList<>();
    private List<ProductResponse> lowStock = new ArrayList<>();
    private List<ProductResponse> topExpensive = new ArrayList<>();

    public StatisticsResponse() {
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getTotalInventoryValue() {
        return totalInventoryValue;
    }

    public void setTotalInventoryValue(BigDecimal totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public List<CategoryStatisticsResponse> getByCategory() {
        return byCategory;
    }

    public void setByCategory(List<CategoryStatisticsResponse> byCategory) {
        this.byCategory = byCategory;
    }

    public List<ProductResponse> getLowStock() {
        return lowStock;
    }

    public void setLowStock(List<ProductResponse> lowStock) {
        this.lowStock = lowStock;
    }

    public List<ProductResponse> getTopExpensive() {
        return topExpensive;
    }

    public void setTopExpensive(List<ProductResponse> topExpensive) {
        this.topExpensive = topExpensive;
    }
}

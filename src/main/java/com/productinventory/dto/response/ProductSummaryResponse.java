package com.productinventory.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/** San pham rut gon, dung ben trong nhom category cua ket qua search. */
public class ProductSummaryResponse {

    private Integer productId;
    private String productName;
    private String material;
    private BigDecimal price;
    private Integer quantity;
    private LocalDate releaseDate;

    public ProductSummaryResponse() {
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
}

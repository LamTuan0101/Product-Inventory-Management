package com.productinventory.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProductRequest {

    @Schema(description = "Phai bat dau bang chu HOA, gom 3-51 ky tu chu/so/khoang trang",
            example = "SmartWatch Z3")
    @NotBlank(message = "Product name is required")
    @Pattern(
        regexp = "^[A-Z][a-zA-Z0-9\\s]{2,50}$",
        message = "Product name must start with an uppercase letter and contain 3 to 51 valid characters"
    )
    private String productName;

    @Schema(example = "Metal")
    @Size(max = 100, message = "Material must not exceed 100 characters")
    private String material;

    @Schema(description = "Phai > 0", example = "149.99")
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @Schema(description = "Phai >= 0", example = "30")
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity must be greater than or equal to 0")
    private Integer quantity;

    @Schema(example = "2024-03-01")
    private LocalDate releaseDate;

    @Schema(description = "ID cua Category da ton tai", example = "2")
    private Integer categoryId;

    public ProductRequest() {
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

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
}

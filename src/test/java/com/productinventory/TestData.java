package com.productinventory;

import com.productinventory.entity.Category;
import com.productinventory.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Du lieu mau dung chung cho cac unit test (khong can database). */
public final class TestData {

    private TestData() {
    }

    public static Category category(int id, String name) {
        Category category = new Category();
        category.setCategoryId(id);
        category.setCategoryName(name);
        category.setDescription(name + " description");
        return category;
    }

    public static Product product(
            int id,
            String name,
            String material,
            String price,
            Integer quantity,
            Category category) {

        Product product = new Product();
        product.setProductId(id);
        product.setProductName(name);
        product.setMaterial(material);
        product.setPrice(price == null ? null : new BigDecimal(price));
        product.setQuantity(quantity);
        product.setReleaseDate(LocalDate.of(2024, 1, id));
        product.setCategory(category);
        return product;
    }
}

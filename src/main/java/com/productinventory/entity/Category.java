package com.productinventory.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Category", schema = "dbo")
public class Category {

    @Id
    @Column(name = "CategoryID", nullable = false)
    private Integer categoryId;

    @Column(name = "CategoryName", nullable = false, length = 255)
    private String categoryName;

    @Column(name = "Description", length = 500)
    private String description;

    public Category() {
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
}
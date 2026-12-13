package com.productinventory.repository;

import com.productinventory.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductSearchRepository extends JpaRepository<Product, Integer> {

    // name/category luon khac null ("" nghia la khong loc) de tranh loi kieu tham so null tren SQL Server
    @Query("""
        SELECT p
        FROM Product p
        LEFT JOIN FETCH p.category c
        WHERE (:name = '' OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :name, '%')))
          AND (:category = '' OR LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :category, '%')))
        ORDER BY c.categoryName, p.productName
        """)
    List<Product> searchProducts(
            @Param("name") String name,
            @Param("category") String category
    );
}

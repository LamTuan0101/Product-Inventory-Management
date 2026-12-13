package com.productinventory.repository;

import com.productinventory.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Override
    @EntityGraph(attributePaths = {"category"})
    List<Product> findAll();

    @Override
    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findById(Integer productId);

    // Bang Product khong co IDENTITY nen tu sinh ID = max + 1
    @Query("SELECT COALESCE(MAX(p.productId), 0) FROM Product p")
    Integer findMaxProductId();
}

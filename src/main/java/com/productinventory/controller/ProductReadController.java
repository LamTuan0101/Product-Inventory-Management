
package com.productinventory.controller;

import com.productinventory.dto.response.ProductResponse;
import com.productinventory.service.ProductReadService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductReadController {

    private final ProductReadService productReadService;

    public ProductReadController(ProductReadService productReadService) {
        this.productReadService = productReadService;
    }

    // GET /api/products
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        List<ProductResponse> products =
                productReadService.getAllProducts();

        return ResponseEntity.ok(products);
    }

    // GET /api/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Integer id) {

        ProductResponse product =
                productReadService.getProductById(id);

        return ResponseEntity.ok(product);
    }
}

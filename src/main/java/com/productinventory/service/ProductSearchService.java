package com.productinventory.service;

import com.productinventory.dto.response.ProductSearchResponse;

import java.util.List;

public interface ProductSearchService {

    List<ProductSearchResponse> searchProducts(String name, String category);
}

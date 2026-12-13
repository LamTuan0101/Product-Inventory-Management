package com.productinventory.service;

import com.productinventory.dto.request.ProductRequest;
import com.productinventory.dto.response.ProductResponse;

public interface ProductWriteService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Integer productId, ProductRequest request);
}
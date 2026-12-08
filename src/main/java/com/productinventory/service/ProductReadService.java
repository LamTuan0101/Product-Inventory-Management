
package com.productinventory.service;

import com.productinventory.dto.response.ProductResponse;

import java.util.List;

public interface ProductReadService {

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Integer productId);
}

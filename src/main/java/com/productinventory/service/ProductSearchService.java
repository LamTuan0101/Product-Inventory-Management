package com.productinventory.service;

import com.productinventory.dto.request.ProductFilter;
import com.productinventory.dto.response.PageResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.dto.response.ProductSearchResponse;

import java.util.List;

public interface ProductSearchService {

    //Tim kiem, ket qua nhom theo category.
    List<ProductSearchResponse> searchProducts(ProductFilter filter);

    // Danh sach phang theo bo loc (dung cho export).
    List<ProductResponse> listProducts(ProductFilter filter);

    // Phan trang + sap xep theo bo loc.
    PageResponse<ProductResponse> pageProducts(
            ProductFilter filter,
            int page,
            int size,
            String sort,
            String direction);
}

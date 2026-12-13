package com.productinventory.service;

import com.productinventory.dto.response.ProductResponse;

import java.util.List;

public interface ProductExportService {

    /** CSV UTF-8 (co BOM de Excel doc dung tieng Viet). */
    byte[] exportCsv(List<ProductResponse> products);

    /** File Excel .xlsx */
    byte[] exportExcel(List<ProductResponse> products);
}

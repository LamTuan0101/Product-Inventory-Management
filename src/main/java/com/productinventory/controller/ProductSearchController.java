package com.productinventory.controller;

import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.dto.response.ProductSearchResponse;
import com.productinventory.service.ProductSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products")
public class ProductSearchController {

    private final ProductSearchService productSearchService;

    public ProductSearchController(ProductSearchService productSearchService) {
        this.productSearchService = productSearchService;
    }

    @Operation(summary = "Filter products by name and category (grouped by category)",
            description = "Roles: admin, manager, analyst. Bo trong tham so = khong loc theo tham so do.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK - danh sach nhom theo category"),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<ProductSearchResponse>> searchProducts(
            @Parameter(description = "Tim theo ten san pham (chua chuoi)", example = "watch")
            @RequestParam(required = false) String name,
            @Parameter(description = "Tim theo ten category (chua chuoi)", example = "Wearables")
            @RequestParam(required = false) String category) {

        return ResponseEntity.ok(productSearchService.searchProducts(name, category));
    }
}

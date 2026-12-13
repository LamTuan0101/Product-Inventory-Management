package com.productinventory.controller;

import com.productinventory.dto.request.ProductFilter;
import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.dto.response.PageResponse;
import com.productinventory.dto.response.ProductResponse;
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

import java.math.BigDecimal;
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
            description = "Roles: admin, manager, analyst. Bo trong tham so = khong loc theo tham so do. "
                    + "Loc nang cao: material, minPrice, maxPrice, inStock.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK - danh sach nhom theo category"),
        @ApiResponse(responseCode = "400", description = "Tham so khong hop le (PR40001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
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
            @RequestParam(required = false) String category,
            @Parameter(description = "Tim theo chat lieu (chua chuoi)", example = "Plastic")
            @RequestParam(required = false) String material,
            @Parameter(description = "Gia toi thieu", example = "50")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Gia toi da", example = "300")
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "true = con hang, false = het hang")
            @RequestParam(required = false) Boolean inStock) {

        ProductFilter filter =
                new ProductFilter(name, category, material, minPrice, maxPrice, inStock);

        return ResponseEntity.ok(productSearchService.searchProducts(filter));
    }

    @Operation(summary = "List products with pagination, sorting and filters",
            description = "Roles: admin, manager, analyst. sort: productId | productName | price | quantity | releaseDate. "
                    + "direction: asc | desc. page bat dau tu 0, size toi da 100.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK - trang ket qua"),
        @ApiResponse(responseCode = "400", description = "Tham so khong hop le (PR40001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/page")
    public ResponseEntity<PageResponse<ProductResponse>> pageProducts(
            @Parameter(description = "So trang (tu 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "So dong moi trang (1-100)", example = "5")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Truong sap xep", example = "price")
            @RequestParam(defaultValue = "productId") String sort,
            @Parameter(description = "asc hoac desc", example = "desc")
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock) {

        ProductFilter filter =
                new ProductFilter(name, category, material, minPrice, maxPrice, inStock);

        return ResponseEntity.ok(
                productSearchService.pageProducts(filter, page, size, sort, direction));
    }
}

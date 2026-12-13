package com.productinventory.controller;

import com.productinventory.dto.request.ProductRequest;
import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.service.ProductWriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products")
public class ProductWriteController {

    private final ProductWriteService productWriteService;

    public ProductWriteController(ProductWriteService productWriteService) {
        this.productWriteService = productWriteService;
    }

    @Operation(summary = "Add a new product",
            description = "Roles: admin, manager. ProductID duoc he thong tu sinh.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tao thanh cong"),
        @ApiResponse(responseCode = "400", description = "Du lieu khong hop le (PR40001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response = productWriteService.createProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update a product",
            description = "Roles: admin, manager")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cap nhat thanh cong"),
        @ApiResponse(responseCode = "400", description = "Du lieu khong hop le (PR40001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Khong tim thay san pham (PR40401)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @Parameter(description = "Product ID", example = "3")
            @PathVariable Integer id,
            @Valid @RequestBody ProductRequest request) {

        return ResponseEntity.ok(productWriteService.updateProduct(id, request));
    }
}

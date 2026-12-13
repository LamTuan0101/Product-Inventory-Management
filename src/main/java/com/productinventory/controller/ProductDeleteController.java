package com.productinventory.controller;

import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.dto.response.MessageResponse;
import com.productinventory.service.ProductDeleteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products")
public class ProductDeleteController {

    private final ProductDeleteService productDeleteService;

    public ProductDeleteController(ProductDeleteService productDeleteService) {
        this.productDeleteService = productDeleteService;
    }

    @Operation(summary = "Remove a product", description = "Roles: admin only")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Xoa thanh cong"),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Khong tim thay san pham (PR40401)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteProduct(
            @Parameter(description = "Product ID", example = "10")
            @PathVariable Integer id) {

        productDeleteService.deleteProduct(id);
        return ResponseEntity.ok(new MessageResponse("Product deleted successfully"));
    }
}

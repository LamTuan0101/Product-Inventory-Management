package com.productinventory.controller;

import com.productinventory.dto.request.ProductFilter;
import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.service.ProductExportService;
import com.productinventory.service.ProductSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Export")
public class ProductExportController {

    private static final String XLSX_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final ProductSearchService productSearchService;
    private final ProductExportService productExportService;

    public ProductExportController(
            ProductSearchService productSearchService,
            ProductExportService productExportService) {
        this.productSearchService = productSearchService;
        this.productExportService = productExportService;
    }

    @Operation(summary = "Export products to CSV or Excel",
            description = "Roles: admin, manager, analyst. format = csv (mac dinh) hoac xlsx. "
                    + "Co the dung cung bo loc nhu /search.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "File tai ve"),
        @ApiResponse(responseCode = "400", description = "Tham so khong hop le (PR40001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportProducts(
            @Parameter(description = "csv hoac xlsx", example = "xlsx")
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock) {

        String fmt = format == null ? "" : format.trim().toLowerCase(Locale.ROOT);

        if (!fmt.equals("csv") && !fmt.equals("xlsx")) {
            throw new InvalidInputException("Format must be csv or xlsx");
        }

        ProductFilter filter =
                new ProductFilter(name, category, material, minPrice, maxPrice, inStock);

        List<ProductResponse> products = productSearchService.listProducts(filter);

        byte[] data;
        String contentType;

        if (fmt.equals("xlsx")) {
            data = productExportService.exportExcel(products);
            contentType = XLSX_TYPE;
        } else {
            data = productExportService.exportCsv(products);
            contentType = "text/csv; charset=UTF-8";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"products." + fmt + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(data);
    }
}

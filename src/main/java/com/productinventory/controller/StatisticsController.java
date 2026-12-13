package com.productinventory.controller;

import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.dto.response.StatisticsResponse;
import com.productinventory.service.StatisticsService;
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
@RequestMapping("/api/statistics")
@Tag(name = "Statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @Operation(summary = "Inventory statistics",
            description = "Roles: admin, manager, analyst. Tong san pham, tong ton kho, gia tri kho, "
                    + "thong ke theo category, san pham sap het hang, san pham gia cao nhat.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Tham so khong hop le (PR40001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Chua dang nhap / token sai (PR40101)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Khong du quyen (PR40301)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<StatisticsResponse> getStatistics(
            @Parameter(description = "San pham co quantity < nguong nay la 'sap het hang'", example = "50")
            @RequestParam(defaultValue = "50") int lowStockThreshold,
            @Parameter(description = "So san pham gia cao nhat (1-50)", example = "5")
            @RequestParam(defaultValue = "5") int top) {

        return ResponseEntity.ok(statisticsService.getStatistics(lowStockThreshold, top));
    }
}

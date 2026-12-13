package com.productinventory;

import com.productinventory.controller.AuthController;
import com.productinventory.controller.ProductDeleteController;
import com.productinventory.controller.ProductExportController;
import com.productinventory.controller.ProductSearchController;
import com.productinventory.controller.ProductWriteController;
import com.productinventory.controller.StatisticsController;
import com.productinventory.dto.request.LoginRequest;
import com.productinventory.dto.request.ProductFilter;
import com.productinventory.dto.request.ProductRequest;
import com.productinventory.dto.response.LoginResponse;
import com.productinventory.dto.response.MessageResponse;
import com.productinventory.dto.response.PageResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.dto.response.StatisticsResponse;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.service.AuthService;
import com.productinventory.service.ProductDeleteService;
import com.productinventory.service.ProductExportService;
import com.productinventory.service.ProductSearchService;
import com.productinventory.service.ProductWriteService;
import com.productinventory.service.StatisticsService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiem tra tang controller: dung ma HTTP tra ve va viec goi service.
 * (Khong can SQL Server. Kiem tra end-to-end da co trong bo Postman.)
 */
class ApiIntegrationTest {

    @Test
    void loginReturns200WithToken() {
        AuthService authService = mock(AuthService.class);
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new LoginResponse("tok", "admin"));

        ResponseEntity<LoginResponse> response =
                new AuthController(authService).login(new LoginRequest());

        assertEquals(200, response.getStatusCode().value());
        assertEquals("tok", response.getBody().getToken());
        assertEquals("admin", response.getBody().getRole());
    }

    @Test
    void createProductReturns201() {
        ProductWriteService writeService = mock(ProductWriteService.class);
        ProductResponse created = new ProductResponse();
        created.setProductId(11);
        when(writeService.createProduct(any(ProductRequest.class))).thenReturn(created);

        ResponseEntity<ProductResponse> response =
                new ProductWriteController(writeService).createProduct(new ProductRequest());

        assertEquals(201, response.getStatusCode().value());
        assertEquals(11, response.getBody().getProductId());
    }

    @Test
    void deleteProductReturns200WithMessage() {
        ProductDeleteService deleteService = mock(ProductDeleteService.class);

        ResponseEntity<MessageResponse> response =
                new ProductDeleteController(deleteService).deleteProduct(5);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().getMessage().contains("deleted"));
        verify(deleteService).deleteProduct(5);
    }

    @Test
    void pageEndpointPassesParametersToService() {
        ProductSearchService searchService = mock(ProductSearchService.class);
        PageResponse<ProductResponse> page = new PageResponse<>(List.of(), 1, 5, 0);
        when(searchService.pageProducts(any(ProductFilter.class), eq(1), eq(5), eq("price"), eq("desc")))
                .thenReturn(page);

        ResponseEntity<PageResponse<ProductResponse>> response =
                new ProductSearchController(searchService)
                        .pageProducts(1, 5, "price", "desc", null, null, null, null, null, null);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().getPage());
    }

    @Test
    void exportCsvSetsDownloadHeaders() {
        ProductSearchService searchService = mock(ProductSearchService.class);
        ProductExportService exportService = mock(ProductExportService.class);
        when(searchService.listProducts(any(ProductFilter.class))).thenReturn(List.of());
        when(exportService.exportCsv(any())).thenReturn("id".getBytes(StandardCharsets.UTF_8));

        ResponseEntity<byte[]> response = new ProductExportController(searchService, exportService)
                .exportProducts("csv", null, null, null, null, null, null);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("products.csv"));
        assertTrue(response.getHeaders().getContentType().toString().contains("text/csv"));
    }

    @Test
    void exportXlsxUsesExcelContentType() {
        ProductSearchService searchService = mock(ProductSearchService.class);
        ProductExportService exportService = mock(ProductExportService.class);
        when(searchService.listProducts(any(ProductFilter.class))).thenReturn(List.of());
        when(exportService.exportExcel(any())).thenReturn(new byte[] {'P', 'K'});

        ResponseEntity<byte[]> response = new ProductExportController(searchService, exportService)
                .exportProducts("XLSX", null, null, null, null, null, null);

        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("products.xlsx"));
        assertTrue(response.getHeaders().getContentType().toString().contains("spreadsheetml"));
    }

    @Test
    void exportWithUnknownFormatIsBadRequest() {
        ProductExportController controller = new ProductExportController(
                mock(ProductSearchService.class), mock(ProductExportService.class));

        assertThrows(InvalidInputException.class,
                () -> controller.exportProducts("pdf", null, null, null, null, null, null));
    }

    @Test
    void statisticsEndpointReturns200() {
        StatisticsService statisticsService = mock(StatisticsService.class);
        when(statisticsService.getStatistics(50, 5)).thenReturn(new StatisticsResponse());

        ResponseEntity<StatisticsResponse> response =
                new StatisticsController(statisticsService).getStatistics(50, 5);

        assertEquals(200, response.getStatusCode().value());
    }
}

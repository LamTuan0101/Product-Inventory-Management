package com.productinventory;

import com.productinventory.dto.response.CategoryResponse;
import com.productinventory.dto.response.ProductResponse;
import com.productinventory.service.impl.ProductExportServiceImpl;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductExportServiceTest {

    private final ProductExportServiceImpl service = new ProductExportServiceImpl();

    private ProductResponse product(int id, String name, String material) {
        CategoryResponse category = new CategoryResponse();
        category.setCategoryId(2);
        category.setCategoryName("Wearables");

        ProductResponse response = new ProductResponse();
        response.setProductId(id);
        response.setProductName(name);
        response.setMaterial(material);
        response.setPrice(new BigDecimal("149.99"));
        response.setQuantity(75);
        response.setReleaseDate(LocalDate.of(2024, 3, 1));
        response.setCategory(category);
        return response;
    }

    @Test
    void csvHasBomHeaderAndRows() {
        byte[] data = service.exportCsv(List.of(product(3, "Smartwatch Z3", "Metal")));
        String text = new String(data, StandardCharsets.UTF_8);

        assertTrue(text.startsWith("\uFEFFProductID,ProductName,Category,Material,Price,Quantity,ReleaseDate"));
        assertTrue(text.contains("3,Smartwatch Z3,Wearables,Metal,149.99,75,2024-03-01"));
    }

    @Test
    void csvEscapesCommasAndQuotes() {
        byte[] data = service.exportCsv(List.of(product(1, "Name One", "Glass, \"tempered\"")));
        String text = new String(data, StandardCharsets.UTF_8);

        assertTrue(text.contains("\"Glass, \"\"tempered\"\"\""));
    }

    @Test
    void csvNeutralizesFormulaInjection() {
        byte[] data = service.exportCsv(List.of(product(1, "Name One", "=HYPERLINK(\"x\")")));
        String text = new String(data, StandardCharsets.UTF_8);

        assertTrue(text.contains("'=HYPERLINK"));
    }

    @Test
    void excelFileCanBeReadBack() throws Exception {
        byte[] data = service.exportExcel(List.of(
                product(3, "Smartwatch Z3", "Metal"),
                product(8, "Fitness Band Plus", "Rubber")));

        // .xlsx la file zip -> bat dau bang "PK"
        assertEquals('P', data[0]);
        assertEquals('K', data[1]);

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(data))) {
            Sheet sheet = workbook.getSheet("Products");

            assertEquals(2, sheet.getLastRowNum());
            assertEquals("ProductName", sheet.getRow(0).getCell(1).getStringCellValue());
            assertEquals("Smartwatch Z3", sheet.getRow(1).getCell(1).getStringCellValue());
            assertEquals(149.99, sheet.getRow(1).getCell(4).getNumericCellValue(), 0.001);
            assertEquals("Fitness Band Plus", sheet.getRow(2).getCell(1).getStringCellValue());
        }
    }
}

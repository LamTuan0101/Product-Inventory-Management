package com.productinventory.service.impl;

import com.productinventory.dto.response.ProductResponse;
import com.productinventory.enums.ErrorCode;
import com.productinventory.exception.AppException;
import com.productinventory.service.ProductExportService;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ProductExportServiceImpl implements ProductExportService {

    private static final String[] HEADERS = {
        "ProductID", "ProductName", "Category", "Material",
        "Price", "Quantity", "ReleaseDate"
    };

    @Override
    public byte[] exportCsv(List<ProductResponse> products) {

        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append(String.join(",", HEADERS)).append("\r\n");

        for (ProductResponse p : products) {
            sb.append(p.getProductId()).append(',')
              .append(csv(p.getProductName())).append(',')
              .append(csv(categoryName(p))).append(',')
              .append(csv(p.getMaterial())).append(',')
              .append(p.getPrice() == null ? "" : p.getPrice().toPlainString()).append(',')
              .append(p.getQuantity() == null ? "" : p.getQuantity()).append(',')
              .append(p.getReleaseDate() == null ? "" : p.getReleaseDate().toString())
              .append("\r\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exportExcel(List<ProductResponse> products) {

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Products");

            Font bold = workbook.createFont();
            bold.setBold(true);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(bold);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                header.createCell(i).setCellValue(HEADERS[i]);
                header.getCell(i).setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (ProductResponse p : products) {
                Row row = sheet.createRow(rowIndex++);

                if (p.getProductId() != null) {
                    row.createCell(0).setCellValue(p.getProductId());
                }
                row.createCell(1).setCellValue(nullToEmpty(p.getProductName()));
                row.createCell(2).setCellValue(categoryName(p));
                row.createCell(3).setCellValue(nullToEmpty(p.getMaterial()));
                if (p.getPrice() != null) {
                    row.createCell(4).setCellValue(p.getPrice().doubleValue());
                }
                if (p.getQuantity() != null) {
                    row.createCell(5).setCellValue(p.getQuantity());
                }
                row.createCell(6).setCellValue(
                        p.getReleaseDate() == null ? "" : p.getReleaseDate().toString());
            }

            int[] widths = {10, 32, 20, 22, 12, 10, 14};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (IOException ex) {
            throw new AppException(ErrorCode.SERVER_ERROR, "Could not generate Excel file");
        }
    }

    private String categoryName(ProductResponse p) {
        return p.getCategory() == null ? "" : nullToEmpty(p.getCategory().getCategoryName());
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    // Escape CSV + chan CSV injection (=, +, -, @ o dau o)
    private String csv(String value) {
        String v = nullToEmpty(value);

        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }

        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }

        return v;
    }
}

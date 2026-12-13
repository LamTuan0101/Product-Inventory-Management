package com.productinventory;

import com.productinventory.dto.request.ProductRequest;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.validation.ProductValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductValidatorTest {

    private final ProductValidator validator = new ProductValidator();

    private ProductRequest validRequest() {
        ProductRequest request = new ProductRequest();
        request.setProductName("SmartWatch Z3");
        request.setPrice(new BigDecimal("149.99"));
        request.setQuantity(30);
        request.setCategoryId(2);
        return request;
    }

    @Test
    void validRequestPasses() {
        assertDoesNotThrow(() -> validator.validate(validRequest()));
    }

    @Test
    void blankNameIsRequired() {
        ProductRequest request = validRequest();
        request.setProductName("  ");

        InvalidInputException ex =
                assertThrows(InvalidInputException.class, () -> validator.validate(request));
        assertEquals("Product name is required", ex.getMessage());
    }

    @Test
    void lowercaseFirstLetterIsRejected() {
        ProductRequest request = validRequest();
        request.setProductName("smartwatch");

        assertThrows(InvalidInputException.class, () -> validator.validate(request));
    }

    @Test
    void nameWithSpecialCharactersIsRejected() {
        ProductRequest request = validRequest();
        request.setProductName("Watch @#$");

        assertThrows(InvalidInputException.class, () -> validator.validate(request));
    }

    @Test
    void nameShorterThanThreeCharactersIsRejected() {
        ProductRequest request = validRequest();
        request.setProductName("Ab");

        assertThrows(InvalidInputException.class, () -> validator.validate(request));
    }

    @Test
    void zeroPriceIsRejected() {
        ProductRequest request = validRequest();
        request.setPrice(BigDecimal.ZERO);

        InvalidInputException ex =
                assertThrows(InvalidInputException.class, () -> validator.validate(request));
        assertEquals("Price must be greater than 0", ex.getMessage());
    }

    @Test
    void negativeQuantityIsRejected() {
        ProductRequest request = validRequest();
        request.setQuantity(-1);

        assertThrows(InvalidInputException.class, () -> validator.validate(request));
    }

    @Test
    void zeroQuantityIsAllowed() {
        ProductRequest request = validRequest();
        request.setQuantity(0);

        assertDoesNotThrow(() -> validator.validate(request));
    }

    @Test
    void nonPositiveCategoryIdIsRejected() {
        ProductRequest request = validRequest();
        request.setCategoryId(0);

        assertThrows(InvalidInputException.class, () -> validator.validate(request));
    }
}

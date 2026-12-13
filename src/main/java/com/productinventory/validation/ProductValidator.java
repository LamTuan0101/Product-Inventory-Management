package com.productinventory.validation;

import com.productinventory.dto.request.ProductRequest;
import com.productinventory.exception.InvalidInputException;
import org.springframework.stereotype.Component;

/** Kiem tra lai o tang service (phong khi service duoc goi ma khong qua @Valid). */
@Component
public class ProductValidator {

    private static final String NAME_REGEX = "^[A-Z][a-zA-Z0-9\\s]{2,50}$";

    public void validate(ProductRequest request) {

        if (request == null) {
            throw new InvalidInputException("Product request must not be null");
        }

        String productName = request.getProductName();

        if (productName == null || productName.isBlank()) {
            throw new InvalidInputException("Product name is required");
        }

        if (!productName.matches(NAME_REGEX)) {
            throw new InvalidInputException(
                    "Product name must start with an uppercase letter and contain 3 to 51 valid characters"
            );
        }

        if (request.getPrice() == null) {
            throw new InvalidInputException("Price is required");
        }

        if (request.getPrice().signum() <= 0) {
            throw new InvalidInputException("Price must be greater than 0");
        }

        if (request.getQuantity() == null) {
            throw new InvalidInputException("Quantity is required");
        }

        if (request.getQuantity() < 0) {
            throw new InvalidInputException(
                    "Quantity must be greater than or equal to 0"
            );
        }

        if (request.getMaterial() != null
                && request.getMaterial().length() > 100) {
            throw new InvalidInputException(
                    "Material must not exceed 100 characters"
            );
        }

        if (request.getCategoryId() != null
                && request.getCategoryId() <= 0) {
            throw new InvalidInputException(
                    "Category ID must be greater than 0"
            );
        }
    }
}

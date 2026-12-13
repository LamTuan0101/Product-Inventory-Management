
package com.productinventory.exception;

import com.productinventory.enums.ErrorCode;

public class InvalidInputException extends AppException {

    public InvalidInputException(String message) {
        super(ErrorCode.INVALID_INPUT, message);
    }
}

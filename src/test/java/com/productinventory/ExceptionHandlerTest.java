package com.productinventory;

import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.exception.AppException;
import com.productinventory.exception.GlobalExceptionHandler;
import com.productinventory.exception.InvalidInputException;
import com.productinventory.exception.ResourceNotFoundException;
import com.productinventory.enums.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private void assertError(ResponseEntity<ErrorResponse> response, int status, String code) {
        assertEquals(status, response.getStatusCode().value());
        assertEquals(code, response.getBody().getErrorCode());
    }

    @Test
    void invalidInputMapsTo400() {
        ResponseEntity<ErrorResponse> response =
                handler.handleAppException(new InvalidInputException("Price must be greater than 0"));

        assertError(response, 400, "PR40001");
        assertEquals("Price must be greater than 0", response.getBody().getMessage());
    }

    @Test
    void authenticationErrorMapsTo401() {
        assertError(handler.handleAppException(
                new AppException(ErrorCode.AUTHENTICATION_ERROR)), 401, "PR40101");
    }

    @Test
    void notAuthorizedMapsTo403() {
        assertError(handler.handleAppException(
                new AppException(ErrorCode.NOT_AUTHORIZED)), 403, "PR40301");
    }

    @Test
    void resourceNotFoundMapsTo404() {
        assertError(handler.handleAppException(
                new ResourceNotFoundException("Product not found with ID: 5")), 404, "PR40401");
    }

    @Test
    void unexpectedExceptionMapsTo500WithoutLeakingDetails() {
        ResponseEntity<ErrorResponse> response =
                handler.handleGeneralException(new RuntimeException("secret db details"));

        assertError(response, 500, "PR50001");
        assertEquals("Internal server error", response.getBody().getMessage());
    }

    @Test
    void springSecurityExceptionsMapTo401And403() {
        assertError(handler.handleAccessDenied(new AccessDeniedException("no")), 403, "PR40301");
        assertError(handler.handleAuthentication(new BadCredentialsException("bad")), 401, "PR40101");
    }
}

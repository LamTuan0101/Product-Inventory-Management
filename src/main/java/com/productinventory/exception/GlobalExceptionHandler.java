package com.productinventory.exception;

import com.productinventory.dto.response.ErrorResponse;
import com.productinventory.enums.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status, ErrorCode code, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(code.getCode(), message));
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(
            AppException exception) {

        ErrorCode errorCode = exception.getErrorCode();

        HttpStatus status = switch (errorCode) {
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case AUTHENTICATION_ERROR -> HttpStatus.UNAUTHORIZED;
            case NOT_AUTHORIZED -> HttpStatus.FORBIDDEN;
            case RESOURCE_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case SERVER_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return build(status, errorCode, exception.getMessage());
    }

    // Loi validate @Valid -> 400, uu tien thong bao "... is required"
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception) {

        List<FieldError> errors = exception.getBindingResult().getFieldErrors();

        String message = errors.stream()
                .filter(e -> "NotBlank".equals(e.getCode())
                        || "NotNull".equals(e.getCode()))
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElseGet(() -> errors.isEmpty()
                        ? "Invalid input"
                        : errors.get(0).getDefaultMessage());

        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT,
                exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException exception) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT,
                "Invalid request body");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT,
                "Invalid value for parameter: " + exception.getName());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(
            MissingServletRequestParameterException exception) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT,
                "Missing parameter: " + exception.getParameterName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT,
                "HTTP method not supported for this endpoint");
    }

    // URL khong ton tai -> 404 (neu khong se roi vao handler 500)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(
            NoResourceFoundException exception) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND,
                "Resource not found");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException exception) {
        return build(HttpStatus.FORBIDDEN, ErrorCode.NOT_AUTHORIZED,
                "You do not have permission to access this resource");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
            AuthenticationException exception) {
        return build(HttpStatus.UNAUTHORIZED, ErrorCode.AUTHENTICATION_ERROR,
                "Missing, invalid or expired token");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
            Exception exception) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.SERVER_ERROR,
                ErrorCode.SERVER_ERROR.getMessage());
    }
}

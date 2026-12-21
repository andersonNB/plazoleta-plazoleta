package com.pragma.plazoleta.api.config;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.api.constants.ValidationConstants;
import com.pragma.plazoleta.model.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MESSAGE = "message";

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> handleBusiness(BusinessException ex) {
        return ResponseEntity.badRequest().body(Map.of(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : ValidationConstants.INVALID_DATA;
        return ResponseEntity.badRequest().body(Map.of(MESSAGE, message));
    }

    @ExceptionHandler({UserServiceUnavailableException.class, ResourceAccessException.class})
    public ResponseEntity<Map<String, String>> handleUserServiceDown() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(MESSAGE, ErrorMessages.USERS_SERVICE_UNAVAILABLE));
    }


    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(MESSAGE, ex.getMessage()));
    }


    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(ForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(MESSAGE, ex.getMessage()));
    }


    @ExceptionHandler(RestaurantAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleNitExists(RestaurantAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleInvalidParameter(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(Map.of(MESSAGE, ValidationConstants.INVALID_PARAMETER.formatted(ex.getName())));
    }


    @ExceptionHandler(InvalidOrderStatusException.class)
    public ResponseEntity<Map<String, String>> handleInvalidOrderStatus(InvalidOrderStatusException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(MessagingServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleMessagingServiceDown(MessagingServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(TraceabilityServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityServiceDown(TraceabilityServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(MESSAGE, ex.getMessage()));
    }
}

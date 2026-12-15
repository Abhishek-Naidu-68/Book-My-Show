
package com.abhi_project.book_my_show.common.exception;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFound(
                        ResourceNotFoundException ex,
                        HttpServletRequest request) {

                return buildErrorResponse(
                                HttpStatus.NOT_FOUND,
                                ex.getMessage(),
                                request);
        }

        @ExceptionHandler(ResourceConflictException.class)
        public ResponseEntity<ErrorResponse> handleResourceConflict(
                        ResourceConflictException ex,
                        HttpServletRequest request) {

                return buildErrorResponse(
                                HttpStatus.CONFLICT,
                                ex.getMessage(),
                                request);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(
                        Exception ex,
                        HttpServletRequest request) {

                if (ex instanceof org.springframework.web.ErrorResponse error) {
                        return ResponseEntity.status(error.getStatusCode())
                                        .headers(error.getHeaders())
                                        .body(new ErrorResponse(
                                                        Instant.now(),
                                                        error.getStatusCode().value(),
                                                        error.getBody().getTitle(),
                                                        error.getBody().getDetail(),
                                                        request.getRequestURI()));
                }

                logger.error("Unexpected application error", ex);

                return buildErrorResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "An unexpected error occurred",
                                request);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ValidationErrorResponse> handleValidationException(
                        MethodArgumentNotValidException ex,
                        HttpServletRequest request) {

                Map<String, List<String>> fieldErrors = new LinkedHashMap<>();

                for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {

                        String fieldName = fieldError.getField();
                        String errorMessage = fieldError.getDefaultMessage();

                        fieldErrors
                                        .computeIfAbsent(fieldName, key -> new ArrayList<>())
                                        .add(errorMessage);
                }

                ValidationErrorResponse response = new ValidationErrorResponse(
                                Instant.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                "Request validation failed",
                                request.getRequestURI(),
                                fieldErrors);

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(response);
        }

        private ResponseEntity<ErrorResponse> buildErrorResponse(
                        HttpStatus status,
                        String message,
                        HttpServletRequest request) {

                ErrorResponse errorResponse = new ErrorResponse(
                                Instant.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                message,
                                request.getRequestURI());

                return ResponseEntity
                                .status(status)
                                .body(errorResponse);
        }
}

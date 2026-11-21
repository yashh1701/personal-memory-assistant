package com.memoryassistant.exception;

import com.memoryassistant.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice //This class can handle exceptions coming from REST controllers.
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class) //When this particular exception occurs, execute this method.
    public ResponseEntity<ApiErrorResponse> handleValidationException(MethodArgumentNotValidException exception,HttpServletRequest request) {

        ApiErrorResponse error = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(MemoryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleMemoryNotFound(MemoryNotFoundException exception,HttpServletRequest request) {

        ApiErrorResponse response = new ApiErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

}

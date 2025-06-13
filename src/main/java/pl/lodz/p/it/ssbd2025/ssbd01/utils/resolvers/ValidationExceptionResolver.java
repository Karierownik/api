package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;


import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Hidden
@Order(2)
@RestControllerAdvice
public class ValidationExceptionResolver {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<Map<String, String>> invalidParams = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> Map.of(
                        "name", fieldError.getField(),
                        "reason", Objects.requireNonNull(fieldError.getDefaultMessage())  // tu trafia klucz i18n
                ))
                .toList();

        Map<String, Object> problemDetails = new LinkedHashMap<>();
        problemDetails.put("type", "tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:validation.failed");
        problemDetails.put("title", "Validation failed");
        problemDetails.put("detail", "Request validation failed due to one or more field errors.");
        problemDetails.put("status", 400);
        problemDetails.put("instance", request.getRequestURI());
        problemDetails.put("invalidParams", invalidParams);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(ConstraintViolationException exception, HttpServletRequest request) {
        List<Map<String, String>> invalidParams = exception.getConstraintViolations().stream().map(
                        fieldError -> Map.of(
                                "name", fieldError.getPropertyPath().toString(),
                                "reason", Objects.requireNonNull(fieldError.getMessage())  // tu trafia klucz i18n
                        ))
                .toList();


        Map<String, Object> problemDetails = new LinkedHashMap<>();
        problemDetails.put("type", "tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:validation.failed");
        problemDetails.put("title", "Validation failed");
        problemDetails.put("detail", "Request validation failed due to one or more field errors.");
        problemDetails.put("status", 400);
        problemDetails.put("instance", request.getRequestURI());
        problemDetails.put("invalidParams", invalidParams);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

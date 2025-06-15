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
import pl.lodz.p.it.ssbd2025.ssbd01.dto.InvalidParam;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;

import java.util.List;

@Hidden
@Order(2)
@RestControllerAdvice
public class ValidationExceptionResolver {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationProblemDetailsDto> handleValidationException(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<InvalidParam> invalidParams = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> new InvalidParam(fieldError.getField(), fieldError.getDefaultMessage()))
                .toList();

        ValidationProblemDetailsDto problemDetails = ValidationProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:validation.failed")
                .title("Validation failed")
                .detail("Request validation failed due to one or more field errors.")
                .status(400)
                .instance(request.getRequestURI())
                .invalidParams(invalidParams)
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ValidationProblemDetailsDto> handleValidationException(ConstraintViolationException exception, HttpServletRequest request) {
        List<InvalidParam> invalidParams = exception.getConstraintViolations().stream()
                .map(fieldError -> new InvalidParam(fieldError.getPropertyPath().toString(), fieldError.getMessage()))
                .toList();

        ValidationProblemDetailsDto problemDetails = ValidationProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:validation.failed")
                .title("Validation failed")
                .detail("Request validation failed due to one or more field errors.")
                .status(400)
                .instance(request.getRequestURI())
                .invalidParams(invalidParams)
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

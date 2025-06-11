package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadRequestException;

import java.util.LinkedHashMap;
import java.util.Map;

@Hidden
@Order(2)
@RestControllerAdvice
public class BadRequestExceptionResolver {

    @ExceptionHandler(value = {BadRequestException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequestException(BadRequestException e, HttpServletRequest request) {
        Map<String, Object> problemDetails = new LinkedHashMap<>();
        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "") // usuń .exception
                .replaceAll("\\.", "-");           // zamień kropki na myślniki
        problemDetails.put("type", "tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType);
        problemDetails.put("title", "Bad request");
        problemDetails.put("detail", "Request could not be processed due to a client error.");
        problemDetails.put("exception", e.getClass().getSimpleName());
        problemDetails.put("status", HttpStatus.BAD_REQUEST.value());
        problemDetails.put("instance", request.getRequestURI());
        problemDetails.put("message", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

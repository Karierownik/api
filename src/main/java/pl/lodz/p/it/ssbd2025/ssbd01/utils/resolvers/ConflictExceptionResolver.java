package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;

import java.util.Map;

@Hidden
@Order(2)
@RestControllerAdvice
public class ConflictExceptionResolver {

    @ExceptionHandler(value = {ConflictException.class})
    public ResponseEntity<Map<String, Object>> handleConflictException(ConflictException e, HttpServletRequest request) {

        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "")  // usuń .exception
                .replaceAll("\\.", "-");               // zamień kropki na myślniki

        ProblemDetailsBuilder detailsBuilder = new ProblemDetailsBuilder();
        Map<String, Object> problemDetails = detailsBuilder
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:conflict." + kebabType)
                .title("Conflict")
                .detail("Conflict occurred during processing of request")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.CONFLICT.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

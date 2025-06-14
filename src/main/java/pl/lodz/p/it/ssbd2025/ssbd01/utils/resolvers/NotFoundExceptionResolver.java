package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;

import java.util.Map;

@Hidden
@RestControllerAdvice
@Order(2)
public class NotFoundExceptionResolver {

    @ExceptionHandler(value = {NotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFoundException(NotFoundException e, HttpServletRequest request) {

        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "")  // usuń .exception
                .replaceAll("\\.", "-");               // zamień kropki na myślniki

        ProblemDetailsBuilder detailsBuilder = new ProblemDetailsBuilder();
        Map<String, Object> problemDetails = detailsBuilder
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:not-found." + kebabType)
                .title("Not Found")
                .detail("The requested resource could not be found.")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.NOT_FOUND.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

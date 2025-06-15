package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;

@Hidden
@Order(2)
@RestControllerAdvice
public class ConflictExceptionResolver {

    @ExceptionHandler(value = {ConflictException.class})
    public ResponseEntity<ProblemDetailsDto> handleConflictException(ConflictException e, HttpServletRequest request) {

        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "")  // usuń .exception
                .replaceAll("\\.", "-");               // zamień kropki na myślniki

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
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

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
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;

@Hidden
@Order(2)
@RestControllerAdvice
public class PreconditionFailedExceptionResolver {

    @ExceptionHandler(value = {PreconditionFailedException.class})
    public ResponseEntity<ProblemDetailsDto> handlePreconditionFailedException(PreconditionFailedException e, HttpServletRequest request) {
        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "")  // usuń .exception
                .replaceAll("\\.", "-");               // zamień kropki na myślniki

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:precondition-failed." + kebabType)
                .title("Precondition Failed")
                .detail("Precondition for the request failed.")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.PRECONDITION_FAILED.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.PRECONDITION_FAILED)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

}

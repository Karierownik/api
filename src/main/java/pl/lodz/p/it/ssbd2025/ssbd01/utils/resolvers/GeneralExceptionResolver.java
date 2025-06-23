package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.java.Log;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;

@Hidden
@Order(500)
@RestControllerAdvice
@Log
public class GeneralExceptionResolver {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetailsDto> handleGeneralException(Exception e, HttpServletRequest request) {
        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "")  // usuń .exception
                .replaceAll("\\.", "-");               // zamień kropki na myślniki

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:internal-server-error." + kebabType)
                .title("Internal Server Error")
                .detail("An unexpected error occurred while processing the request.")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

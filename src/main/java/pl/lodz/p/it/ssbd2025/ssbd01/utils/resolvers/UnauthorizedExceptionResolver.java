package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.UnauthorizedException;

@Hidden
@Order(2)
@ControllerAdvice
public class UnauthorizedExceptionResolver {

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ProblemDetailsDto> handleUnauthorizedException(UnauthorizedException e, HttpServletRequest request) {
        String message = e.getMessage();
        String kebabType = message
                .replaceFirst("\\.exception$", "")
                .replaceAll("\\.", "-");

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:unauthorized." + kebabType)
                .title("Unauthorized")
                .detail("The request requires user authentication.")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.UNAUTHORIZED.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

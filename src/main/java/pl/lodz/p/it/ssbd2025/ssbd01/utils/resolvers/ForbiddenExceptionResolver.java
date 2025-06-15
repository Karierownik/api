package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;


import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

@Hidden
@Order(2)
@RestControllerAdvice
public class ForbiddenExceptionResolver {

    @ExceptionHandler(value = AccessDeniedException.class)
    public ResponseEntity<ProblemDetailsDto> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {

        String message = I18n.ACCESS_DENIED_EXCEPTION;
        String kebabType = message
                .replaceFirst("\\.exception$", "")  // remove .exception
                .replaceAll("\\.", "-");              // zamień kropki na myślniki

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:forbidden." + kebabType)
                .title("Forbidden")
                .detail("Access to the requested resource is forbidden.")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.FORBIDDEN.value())
                .instance(request.getRequestURI())
                .message(I18n.ACCESS_DENIED_EXCEPTION)
                .build();

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

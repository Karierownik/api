package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ExceptionOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

@RestControllerAdvice
public class ForbiddenExceptionResolver {

    @ExceptionHandler(value = AccessDeniedException.class)
    public ResponseEntity<ExceptionOutputDTO> handleAccessDeniedException(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ExceptionOutputDTO(I18n.ACCESS_DENIED_EXCEPTION));
    }
}

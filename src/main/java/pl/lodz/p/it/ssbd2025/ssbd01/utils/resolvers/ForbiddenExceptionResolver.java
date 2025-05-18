package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;


import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

@Hidden
@Order(2)
@RestControllerAdvice
public class ForbiddenExceptionResolver {

    @ExceptionHandler(value = AccessDeniedException.class)
    public ResponseEntity<MessageOutputDTO> handleAccessDeniedException(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new MessageOutputDTO(I18n.ACCESS_DENIED_EXCEPTION));
    }
}

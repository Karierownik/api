package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.UnauthorizedException;

@Hidden
@Order(2)
@ControllerAdvice
public class UnauthorizedExceptionResolver {

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<MessageOutputDTO> handleUnauthorizedException(UnauthorizedException exception) {
        return ResponseEntity
                .status(401)
                .body(new MessageOutputDTO(exception.getMessage()));
    }
}

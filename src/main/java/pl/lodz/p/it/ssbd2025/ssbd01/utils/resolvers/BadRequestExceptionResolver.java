package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadRequestException;

@Hidden
@Order(2)
@RestControllerAdvice
public class BadRequestExceptionResolver {

    @ExceptionHandler(value = {BadRequestException.class})
    public ResponseEntity<MessageOutputDTO> handleBadRequestException(BadRequestException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageOutputDTO(e.getMessage()));
    }
}

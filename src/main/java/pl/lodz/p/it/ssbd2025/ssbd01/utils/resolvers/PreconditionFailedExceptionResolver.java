package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;

@Hidden
@Order(2)
@RestControllerAdvice
public class PreconditionFailedExceptionResolver {

    @ExceptionHandler(value = {PreconditionFailedException.class})
    public ResponseEntity<MessageOutputDTO> handlePreconditionFailedException(PreconditionFailedException e) {
        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED)
                .body(new MessageOutputDTO(e.getMessage()));
    }

}

package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ExceptionOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;

@Hidden
@Order(2)
@RestControllerAdvice
public class ConflictExceptionResolver {

    @ExceptionHandler(value = {ConflictException.class})
    public ResponseEntity<ExceptionOutputDTO> handleConflictException(ConflictException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ExceptionOutputDTO(e.getMessage()));
    }
}

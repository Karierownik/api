package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ExceptionOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

@Hidden
@RestControllerAdvice
@Order(2)
public class NotFoundExceptionResolver {

    @ExceptionHandler(value = {NotFoundException.class})
    public ResponseEntity<ExceptionOutputDTO> handleNotFoundException(NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ExceptionOutputDTO(e.getMessage()));
    }
}

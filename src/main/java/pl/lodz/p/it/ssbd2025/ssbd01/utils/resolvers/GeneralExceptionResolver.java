package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.java.Log;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;

@Hidden
@Order(500)
@RestControllerAdvice
@Log
public class GeneralExceptionResolver {

//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<MessageOutputDTO> handleGeneralException(Exception e) {
//        log.severe(e.getClass().getName() + ": " + e.getMessage());
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new MessageOutputDTO("internal.server.error"));
//    }
}

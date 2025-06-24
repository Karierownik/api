package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import cz.jirutka.rsql.parser.RSQLParserException;
import io.github.perplexhub.rsql.RSQLException;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.PayloadTooLargeException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

@Hidden
@Order(2)
@RestControllerAdvice
public class BuiltinExceptionResolver {

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetailsDto> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:unsupported-media-type." + kebabType)
                .title("Unsupported media type")
                .detail("Given media type is not supported")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();


        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }


    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetailsDto> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:method-not-allowed." + kebabType)
                .title("Method not allowed")
                .detail("Method is not allowed")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.METHOD_NOT_ALLOWED.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetailsDto> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("Arguments type mismatch")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(I18n.ARGUMENT_TYPE_MISMATCH_EXCEPTION)
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetailsDto> handleHttpMessageNotReadable(HttpMessageNotReadableException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Message not readable")
                .detail("Message is not readable")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetailsDto> handleNoResourceFound(NoResourceFoundException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:not-found." + kebabType)
                .title("Not found")
                .detail("Resource was not found")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.NOT_FOUND.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetailsDto> handleMissingRequestHeader(MissingRequestHeaderException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("Header is missing")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(PayloadTooLargeException.class)
    public ResponseEntity<ProblemDetailsDto> handlePayloadTooLarge(PayloadTooLargeException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("Payload is too large")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(RSQLException.class)
    public ResponseEntity<ProblemDetailsDto> handleRSQLException(RSQLException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("RSQL invalid request")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(RSQLParserException.class)
    public ResponseEntity<ProblemDetailsDto> handleRSQLParseException(RSQLParserException e, HttpServletRequest request) {
        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("RSQL parsing error")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(InvalidDataAccessResourceUsageException.class)
    public ResponseEntity<ProblemDetailsDto> handleInvalidDataAccessResourceUsageException(InvalidDataAccessResourceUsageException e, HttpServletRequest request) {
        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("Invalid data access resource usage")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ProblemDetailsDto> handlePropertyReferenceException(PropertyReferenceException e, HttpServletRequest request) {

        String kebabType = e.getClass().getName().replace("Exception$", "").replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();

        ProblemDetailsDto problemDetails = ProblemDetailsDto.builder()
                .type("tag:pl.lodz.p.it.ssbd2025.ssbd01, 2025:bad-request." + kebabType)
                .title("Bad request")
                .detail("Invalid property reference exception")
                .exception(e.getClass().getSimpleName())
                .status(HttpStatus.BAD_REQUEST.value())
                .instance(request.getRequestURI())
                .message(e.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetails);
    }
}

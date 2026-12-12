package se.connectly.shared.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Gemensam felhantering för REST-API:t. Svaren följer RFC 9457 (ProblemDetail), t.ex.
 * {"title":"Not Found","status":404,"detail":"Uppdraget finns inte"}.
 */
@RestControllerAdvice(basePackages = "se.connectly")
public class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}

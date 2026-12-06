package buralek.site.backend.common.error.application.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * The API's single error handler. Every error leaves as an RFC 7807
 * {@link ProblemDetail}, served as {@code application/problem+json}.
 *
 * <p>The parent class answers Spring MVC's own exceptions (bad JSON, unknown
 * path, wrong method) with their proper 4xx status. Spring picks the most
 * specific handler, so those never reach the catch-all below.
 *
 * <p>This class lives in {@code common} and never imports a feature. A
 * feature-specific error extends a base type in {@code common} instead.
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    static final String UNEXPECTED_ERROR_DETAIL = "An unexpected error occurred.";

    /**
     * Anything nothing else handled. The stack trace goes to the log only: an
     * exception message can carry internals, so the client gets a fixed text.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unhandled exception", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR_DETAIL);
    }
}

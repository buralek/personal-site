package buralek.site.backend.common.error.application.handler;

import buralek.site.backend.common.error.application.dto.InvalidField;
import buralek.site.backend.common.error.application.dto.InvalidFieldBuilder;
import buralek.site.backend.common.error.domain.exception.RateLimitExceededException;
import buralek.site.backend.common.error.domain.exception.RequestRefusedException;
import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.common.error.domain.exception.UpstreamUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * The API's single error handler. Every error leaves as an RFC 7807
 * {@link ProblemDetail}, served as {@code application/problem+json}.
 *
 * <p>The parent class answers Spring MVC's own exceptions (bad JSON, unknown
 * path, wrong method) with their proper 4xx status. Spring picks the most
 * specific handler, so those never reach the catch-all below.
 *
 * <p>No response carries an exception message or echoes a submitted value.
 * Messages can hold internals, and an echo turns the API into a reflector.
 *
 * <p>This class lives in {@code common} and never imports a feature. A
 * feature-specific error extends a base type in {@code common} instead.
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    static final String UNEXPECTED_ERROR_DETAIL = "An unexpected error occurred.";
    static final String NOT_FOUND_DETAIL = "The requested resource does not exist.";
    static final String UPSTREAM_UNAVAILABLE_DETAIL = "A service this API depends on is unavailable. Try again later.";
    static final String RATE_LIMIT_EXCEEDED_DETAIL = "Too many messages. Try again later.";
    static final String REQUEST_REFUSED_DETAIL = "This message was not accepted.";
    static final String INVALID_REQUEST_DETAIL = "The request has invalid fields. See errors.";
    static final String ERRORS_PROPERTY = "errors";

    // Field errors come back in no fixed order. Sorting keeps every response,
    // and every test, the same for the same input.
    private static final Comparator<InvalidField> FIELD_ORDER =
            Comparator.comparing(InvalidField::field).thenComparing(InvalidField::message);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        log.debug("Not found: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, NOT_FOUND_DETAIL);
    }

    /**
     * An external system failed. The cause goes to the log; the client gets a
     * fixed text that names no external system.
     */
    @ExceptionHandler(UpstreamUnavailableException.class)
    public ProblemDetail handleUpstreamUnavailable(UpstreamUnavailableException exception) {
        log.warn("Upstream unavailable: {}", exception.getMessage(), exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, UPSTREAM_UNAVAILABLE_DETAIL);
    }

    /** {@code Retry-After} tells the client how many seconds to wait. */
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ProblemDetail> handleRateLimitExceeded(RateLimitExceededException exception) {
        log.debug("Rate limit exceeded: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(toWholeSeconds(exception.getRetryAfter())))
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, RATE_LIMIT_EXCEEDED_DETAIL));
    }

    /** The fixed text hides the reason, which would tell a spammer which rule to avoid. */
    @ExceptionHandler(RequestRefusedException.class)
    public ProblemDetail handleRequestRefused(RequestRefusedException exception) {
        log.debug("Request refused: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, REQUEST_REFUSED_DETAIL);
    }

    /** A {@code @Valid} body failed, and no other parameter carries a constraint. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        List<InvalidField> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(this::toInvalidField)
                .sorted(FIELD_ORDER)
                .toList();
        return handleExceptionInternal(exception, invalidRequest(status, errors), headers, status, request);
    }

    /**
     * A constrained parameter failed, such as the path id. When any parameter
     * carries a constraint, Spring validates the {@code @Valid} body here too,
     * so this override also reports body fields.
     */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        List<InvalidField> errors = exception.getParameterValidationResults().stream()
                .flatMap(this::toInvalidFields)
                .sorted(FIELD_ORDER)
                .toList();
        return handleExceptionInternal(exception, invalidRequest(status, errors), headers, status, request);
    }

    /**
     * Anything nothing else handled. The stack trace goes to the log only: an
     * exception message can carry internals, so the client gets a fixed text.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unhandled exception", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR_DETAIL);
    }

    // Rounds up: a client that waits a second too little is refused again.
    private long toWholeSeconds(Duration duration) {
        return Math.max(1, duration.plusSeconds(1).minusNanos(1).toSeconds());
    }

    private ProblemDetail invalidRequest(HttpStatusCode status, List<InvalidField> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, INVALID_REQUEST_DETAIL);
        problem.setProperty(ERRORS_PROPERTY, errors);
        return problem;
    }

    private Stream<InvalidField> toInvalidFields(ParameterValidationResult result) {
        if (result instanceof ParameterErrors bodyErrors) {
            return bodyErrors.getFieldErrors().stream().map(this::toInvalidField);
        }
        String name = parameterName(result);
        return result.getResolvableErrors().stream()
                .map(error -> invalidField(name, error));
    }

    // A path parameter is named as it appears in the URL template, such as
    // contact-id, not as the Java parameter.
    private String parameterName(ParameterValidationResult result) {
        PathVariable pathVariable = result.getMethodParameter().getParameterAnnotation(PathVariable.class);
        if (pathVariable != null && !pathVariable.value().isEmpty()) {
            return pathVariable.value();
        }
        return result.getMethodParameter().getParameterName();
    }

    private InvalidField toInvalidField(FieldError error) {
        return invalidField(toSnakeCase(error.getField()), error);
    }

    private InvalidField invalidField(String field, MessageSourceResolvable error) {
        return new InvalidFieldBuilder()
                .field(field)
                .message(String.valueOf(error.getDefaultMessage()))
                .build();
    }

    // Body fields are Java component names. The client sent them through the
    // global snake_case strategy, so the error names them the same way.
    private String toSnakeCase(String javaName) {
        return javaName.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
}

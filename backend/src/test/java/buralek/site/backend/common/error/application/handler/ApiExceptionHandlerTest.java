package buralek.site.backend.common.error.application.handler;

import buralek.site.backend.common.error.domain.exception.RateLimitExceededException;
import buralek.site.backend.common.error.domain.exception.RequestRefusedException;
import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.common.error.domain.exception.UpstreamUnavailableException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Standalone MockMvc: the handler is under test, so a throwaway controller
// raises the errors and no Spring context starts.
class ApiExceptionHandlerTest {

    private static final String SECRET_MESSAGE = "connection to db-host:5432 refused";
    private static final String MISSING_ID = "secret-thing-42";

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new FailingController())
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    @DisplayName("WHEN a handler throws an unexpected exception, THEN 500 as problem+json with the fixed detail")
    void handleUnexpected1() throws Exception {
        mockMvc.perform(get("/failing"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value(ApiExceptionHandler.UNEXPECTED_ERROR_DETAIL));
    }

    @Test
    @DisplayName("WHEN a handler throws an unexpected exception, THEN the response never carries the exception message")
    void handleUnexpected2() throws Exception {
        mockMvc.perform(get("/failing"))
                .andExpect(content().string(not(containsString(SECRET_MESSAGE))));
    }

    @Test
    @DisplayName("WHEN a request uses an unsupported method, THEN 405 from the parent class, not the 500 catch-all")
    void handleUnexpected3() throws Exception {
        mockMvc.perform(post("/failing"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("WHEN a handler throws a ResourceNotFoundException, THEN 404 with the fixed detail and no id")
    void handleNotFound1() throws Exception {
        mockMvc.perform(get("/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiExceptionHandler.NOT_FOUND_DETAIL))
                .andExpect(content().string(not(containsString(MISSING_ID))));
    }

    @Test
    @DisplayName("WHEN a handler throws an UpstreamUnavailableException, THEN 502 as problem+json with the fixed detail")
    void handleUpstreamUnavailable1() throws Exception {
        mockMvc.perform(get("/upstream"))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.detail").value(ApiExceptionHandler.UPSTREAM_UNAVAILABLE_DETAIL));
    }

    @Test
    @DisplayName("WHEN a handler throws an UpstreamUnavailableException, THEN the response names no upstream detail")
    void handleUpstreamUnavailable2() throws Exception {
        mockMvc.perform(get("/upstream"))
                .andExpect(content().string(not(containsString("github"))))
                .andExpect(content().string(not(containsString(SECRET_MESSAGE))));
    }

    @Test
    @DisplayName("WHEN a handler throws a RateLimitExceededException, THEN 429 with Retry-After rounded up to a second")
    void handleRateLimitExceeded1() throws Exception {
        mockMvc.perform(get("/limited"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, "91"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.detail").value(ApiExceptionHandler.RATE_LIMIT_EXCEEDED_DETAIL))
                .andExpect(content().string(not(containsString(SECRET_MESSAGE))));
    }

    @Test
    @DisplayName("WHEN a handler throws a RequestRefusedException, THEN 403 with the fixed detail and no reason")
    void handleRequestRefused1() throws Exception {
        mockMvc.perform(get("/refused"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value(ApiExceptionHandler.REQUEST_REFUSED_DETAIL))
                .andExpect(content().string(not(containsString(SECRET_MESSAGE))));
    }

    // The endpoint has no constrained parameter, so Spring raises
    // MethodArgumentNotValidException, not HandlerMethodValidationException.
    // ContactsControllerTest covers the second path.
    @Test
    @DisplayName("WHEN a @Valid body breaks a constraint, THEN 400 with an errors list naming the field in snake_case")
    void handleMethodArgumentNotValid1() throws Exception {
        mockMvc.perform(post("/validated").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiExceptionHandler.INVALID_REQUEST_DETAIL))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("high_priority"))
                .andExpect(jsonPath("$.errors[0].message").value("must not be null"));
    }

    @RestController
    static class FailingController {

        @GetMapping("/failing")
        String fail() {
            throw new IllegalStateException(SECRET_MESSAGE);
        }

        @GetMapping("/upstream")
        String upstream() {
            throw new UpstreamUnavailableException("api.github.com answered 503 for " + SECRET_MESSAGE);
        }

        @GetMapping("/limited")
        String limited() {
            throw new RateLimitExceededException(SECRET_MESSAGE, Duration.ofMillis(90_001));
        }

        @GetMapping("/refused")
        String refused() {
            throw new RequestRefusedException(SECRET_MESSAGE);
        }

        @GetMapping("/missing")
        String missing() {
            throw new ResourceNotFoundException("thing", MISSING_ID);
        }

        @PostMapping("/validated")
        String validated(@Valid @RequestBody ValidatedRequest request) {
            return "ok";
        }
    }

    record ValidatedRequest(@NotNull Boolean highPriority) {
    }
}

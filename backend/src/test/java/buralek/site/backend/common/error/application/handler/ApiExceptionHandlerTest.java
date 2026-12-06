package buralek.site.backend.common.error.application.handler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Standalone MockMvc: the handler is under test, so a throwaway controller
// raises the errors and no Spring context starts.
class ApiExceptionHandlerTest {

    private static final String SECRET_MESSAGE = "connection to db-host:5432 refused";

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

    @RestController
    static class FailingController {

        @GetMapping("/failing")
        String fail() {
            throw new IllegalStateException(SECRET_MESSAGE);
        }
    }
}

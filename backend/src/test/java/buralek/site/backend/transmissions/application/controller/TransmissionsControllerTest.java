package buralek.site.backend.transmissions.application.controller;

import buralek.site.backend.common.error.domain.exception.RateLimitExceededException;
import buralek.site.backend.common.error.domain.exception.RequestRefusedException;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.transmissions.application.dto.TransmissionRequestBuilder;
import buralek.site.backend.transmissions.application.service.TransmissionApplicationService;
import buralek.site.backend.transmissions.domain.exception.TransmissionNotDeliveredException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs and no request here carries a token, so every
// POST also proves that a visitor needs none.
@WebMvcTest(TransmissionsController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=test-admin-token-0123456789abcdef")
class TransmissionsControllerTest {

    private static final String BODY = "How far is the station?";

    // Literal snake_case keys: a request built from an object would hide a
    // lost naming strategy.
    private static final String VALID_REQUEST = """
            {
              "reply_to": "visitor@example.test",
              "subject": "A question",
              "body": "How far is the station?",
              "copy_to_sender": false
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransmissionApplicationService transmissionApplicationService;

    @Test
    @DisplayName("WHEN posting a valid request without a token, THEN 202 with no body, and every field is bound")
    void postTransmission1() throws Exception {
        send(VALID_REQUEST)
                .andExpect(status().isAccepted())
                .andExpect(content().string(""))
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION));

        verify(transmissionApplicationService).send(new TransmissionRequestBuilder()
                .replyTo("visitor@example.test")
                .subject("A question")
                .body(BODY)
                .copyToSender(false)
                .build());
    }

    @Test
    @DisplayName("WHEN reply_to is not an e-mail address, THEN 400 naming reply_to")
    void postTransmission2() throws Exception {
        expectInvalid(VALID_REQUEST.replace("visitor@example.test", "not-an-address"), "reply_to");
    }

    @Test
    @DisplayName("WHEN copy_to_sender is missing, THEN 400 naming copy_to_sender")
    void postTransmission3() throws Exception {
        expectInvalid("""
                {"reply_to": "visitor@example.test", "subject": "A question", "body": "How far is the station?"}
                """, "copy_to_sender");
    }

    // The JSON escape \\n reaches the DTO as a real line break.
    @Test
    @DisplayName("WHEN the subject holds a line break, THEN 400 naming subject: it could forge an e-mail header")
    void postTransmission4() throws Exception {
        expectInvalid(VALID_REQUEST.replace("A question", "A question\\nBcc: stranger@example.test"), "subject");
    }

    @Test
    @DisplayName("WHEN the body is longer than 5000 characters, THEN 400 naming body")
    void postTransmission5() throws Exception {
        expectInvalid(VALID_REQUEST.replace(BODY, BODY + "x".repeat(5000)), "body");
    }

    @Test
    @DisplayName("WHEN the JSON is malformed, THEN 400 as problem+json without an echo of the request")
    void postTransmission6() throws Exception {
        send("{\"body\": \"" + BODY)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString(BODY))));

        verifyNoInteractions(transmissionApplicationService);
    }

    @Test
    @DisplayName("WHEN a sending limit is reached, THEN 429 with Retry-After in seconds")
    void postTransmission7() throws Exception {
        doThrow(new RateLimitExceededException("The sender limit is reached", Duration.ofMinutes(12)))
                .when(transmissionApplicationService).send(any());

        send(VALID_REQUEST)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, "720"));
    }

    @Test
    @DisplayName("WHEN the message is refused, THEN 403")
    void postTransmission8() throws Exception {
        doThrow(new RequestRefusedException("the spam filter matched"))
                .when(transmissionApplicationService).send(any());

        send(VALID_REQUEST).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("WHEN the mail server fails, THEN 502")
    void postTransmission9() throws Exception {
        doThrow(new TransmissionNotDeliveredException("not sent", new IllegalStateException("smtp down")))
                .when(transmissionApplicationService).send(any());

        send(VALID_REQUEST).andExpect(status().isBadGateway());
    }

    @Test
    @DisplayName("WHEN reading /transmissions without a token, THEN 401: only the POST is public")
    void getTransmissions1() throws Exception {
        mockMvc.perform(get("/transmissions"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions send(String request) throws Exception {
        return mockMvc.perform(post("/transmissions").contentType(MediaType.APPLICATION_JSON).content(request));
    }

    private void expectInvalid(String request, String field) throws Exception {
        send(request)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value(field))
                .andExpect(content().string(not(containsString(BODY))));

        verifyNoInteractions(transmissionApplicationService);
    }
}

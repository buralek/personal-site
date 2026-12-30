package buralek.site.backend.controlpanels.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponse;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.CommitActivityResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponse;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StackChannelResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StackResponse;
import buralek.site.backend.controlpanels.application.dto.StackResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StationStateResponseBuilder;
import buralek.site.backend.controlpanels.application.service.ControlPanelApplicationService;
import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs, so the GET tests also prove that reads need no
// token, and the PUT tests prove that writes do.
@WebMvcTest(ControlPanelsController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=" + ControlPanelsControllerTest.TOKEN)
class ControlPanelsControllerTest {

    static final String TOKEN = "test-admin-token-0123456789abcdef";
    private static final String BEARER = "Bearer " + TOKEN;

    // Literal snake_case keys: a request built from an object would hide a
    // lost naming strategy.
    private static final String AVAILABILITY_REQUEST = """
            {"level": "OPEN", "percent": 20}
            """;
    private static final String STACK_REQUEST = """
            {"channels": [{"label": "Java", "level": 90}, {"label": "Kotlin", "level": 40}]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ControlPanelApplicationService controlPanelApplicationService;

    @Test
    @DisplayName("WHEN calling GET /control-panels without a token, THEN 200 with the four instruments in snake_case")
    void getPanel1() throws Exception {
        when(controlPanelApplicationService.getPanel()).thenReturn(buildPanel(382, 384, List.of(0.1, 0.5, 1.0)));

        // STRICT: no key may be missing, renamed, or added.
        mockMvc.perform(get("/control-panels"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "availability": {"level": "BUSY", "percent": 80},
                          "station_state": {
                            "project": "personal-site",
                            "branch": "main",
                            "commits_this_week": 12,
                            "tests_passing": 382,
                            "tests_total": 384,
                            "status": "succeeded"
                          },
                          "commit_activity": {"total": 42, "heatmap": [0.1, 0.5, 1.0]},
                          "stack": {"channels": [{"label": "Java", "level": 100}]}
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN the panel has a heatmap of 91 days, THEN heatmap is an array of 91 numbers")
    void getPanel2() throws Exception {
        List<Double> heatmap = Collections.nCopies(91, 0.1);
        when(controlPanelApplicationService.getPanel()).thenReturn(buildPanel(382, 384, heatmap));

        mockMvc.perform(get("/control-panels"))
                .andExpect(jsonPath("$.commit_activity.heatmap", hasSize(91)))
                .andExpect(jsonPath("$.commit_activity.heatmap[90]").value(0.1));
    }

    @Test
    @DisplayName("WHEN the panel has no test counts, THEN tests_passing and tests_total are written as explicit nulls")
    void getPanel3() throws Exception {
        when(controlPanelApplicationService.getPanel()).thenReturn(buildPanel(null, null, List.of(0.1)));

        mockMvc.perform(get("/control-panels"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"tests_passing\":null")))
                .andExpect(content().string(containsString("\"tests_total\":null")));
    }

    @Test
    @DisplayName("WHEN GitHub could not be read, THEN 200 with station_state and commit_activity as explicit nulls")
    void getPanel4() throws Exception {
        ControlPanelsResponse full = buildPanel(382, 384, List.of(0.1));
        when(controlPanelApplicationService.getPanel()).thenReturn(new ControlPanelsResponseBuilder()
                .availability(full.availability())
                .stationState(null)
                .commitActivity(null)
                .stack(full.stack())
                .build());

        // STRICT: both GitHub keys are written, as null, and the stored parts stay.
        mockMvc.perform(get("/control-panels"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "availability": {"level": "BUSY", "percent": 80},
                          "station_state": null,
                          "commit_activity": null,
                          "stack": {"channels": [{"label": "Java", "level": 100}]}
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(content().string(containsString("\"station_state\":null")))
                .andExpect(content().string(containsString("\"commit_activity\":null")));
    }

    @Test
    @DisplayName("WHEN calling GET /control-panels/availability without a token, THEN 200 with the availability")
    void getAvailability1() throws Exception {
        when(controlPanelApplicationService.getAvailability())
                .thenReturn(buildAvailability(AvailabilityLevel.BUSY, 80));

        mockMvc.perform(get("/control-panels/availability"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"level\": \"BUSY\", \"percent\": 80}", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling GET /control-panels/stack without a token, THEN 200 with the channels in order")
    void getStack1() throws Exception {
        when(controlPanelApplicationService.getStack()).thenReturn(buildStack("AI engineering", "Java"));

        mockMvc.perform(get("/control-panels/stack"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channels[0].label").value("AI engineering"))
                .andExpect(jsonPath("$.channels[1].label").value("Java"));
    }

    @Test
    @DisplayName("WHEN calling PUT /control-panels/availability with the token, THEN 200 with the stored availability")
    void putAvailability1() throws Exception {
        when(controlPanelApplicationService.putAvailability(any()))
                .thenReturn(buildAvailability(AvailabilityLevel.OPEN, 20));

        mockMvc.perform(putJson("/control-panels/availability", AVAILABILITY_REQUEST)
                        .header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"level\": \"OPEN\", \"percent\": 20}", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT /control-panels/availability without a token, THEN 401 and the service is not called")
    void putAvailability2() throws Exception {
        mockMvc.perform(putJson("/control-panels/availability", AVAILABILITY_REQUEST))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(controlPanelApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT /control-panels/availability with a wrong token, THEN 401 and the service is not called")
    void putAvailability3() throws Exception {
        mockMvc.perform(putJson("/control-panels/availability", AVAILABILITY_REQUEST)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token-0123456789abcdefghijkl"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(controlPanelApplicationService);
    }

    @Test
    @DisplayName("WHEN the availability lacks percent, THEN 400 naming percent and the service is not called")
    void putAvailability4() throws Exception {
        expectInvalid("/control-panels/availability", "{\"level\": \"OPEN\"}", "percent");
    }

    @Test
    @DisplayName("WHEN percent is 101, THEN 400 naming percent and the service is not called")
    void putAvailability5() throws Exception {
        expectInvalid("/control-panels/availability", "{\"level\": \"OPEN\", \"percent\": 101}", "percent");
    }

    // Jackson rejects the value while it reads the body, before validation
    // runs, so the problem carries no errors list.
    @Test
    @DisplayName("WHEN level is not one of the three values, THEN 400 and the service is not called")
    void putAvailability6() throws Exception {
        mockMvc.perform(putJson("/control-panels/availability", "{\"level\": \"MAYBE\", \"percent\": 20}")
                        .header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(controlPanelApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT /control-panels/stack with the token, THEN 200 with the stored stack")
    void putStack1() throws Exception {
        when(controlPanelApplicationService.putStack(any())).thenReturn(buildStack("Java", "Kotlin"));

        mockMvc.perform(putJson("/control-panels/stack", STACK_REQUEST).header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channels", hasSize(2)))
                .andExpect(jsonPath("$.channels[1].label").value("Kotlin"));
    }

    @Test
    @DisplayName("WHEN calling PUT /control-panels/stack without a token, THEN 401 and the service is not called")
    void putStack2() throws Exception {
        mockMvc.perform(putJson("/control-panels/stack", STACK_REQUEST))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(controlPanelApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT /control-panels/stack with a wrong token, THEN 401 and the service is not called")
    void putStack3() throws Exception {
        mockMvc.perform(putJson("/control-panels/stack", STACK_REQUEST)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token-0123456789abcdefghijkl"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(controlPanelApplicationService);
    }

    @Test
    @DisplayName("WHEN the stack has no channels, THEN 400 naming channels and the service is not called")
    void putStack4() throws Exception {
        expectInvalid("/control-panels/stack", "{\"channels\": []}", "channels");
    }

    @Test
    @DisplayName("WHEN the stack has 13 channels, THEN 400 naming channels and the service is not called")
    void putStack5() throws Exception {
        String channels = IntStream.rangeClosed(1, 13)
                .mapToObj(index -> "{\"label\": \"Tech " + index + "\", \"level\": 50}")
                .collect(Collectors.joining(", "));

        expectInvalid("/control-panels/stack", "{\"channels\": [" + channels + "]}", "channels");
    }

    @Test
    @DisplayName("WHEN a channel's label is blank, THEN 400 naming that channel's label and the service is not called")
    void putStack6() throws Exception {
        expectInvalid("/control-panels/stack", "{\"channels\": [{\"label\": \" \", \"level\": 50}]}",
                "channels[0].label");
    }

    @Test
    @DisplayName("WHEN a channel's level is 101, THEN 400 naming that channel's level and the service is not called")
    void putStack7() throws Exception {
        expectInvalid("/control-panels/stack", "{\"channels\": [{\"label\": \"Java\", \"level\": 101}]}",
                "channels[0].level");
    }

    @Test
    @DisplayName("WHEN two channels share a label, THEN 400 naming labels_unique and the service is not called")
    void putStack8() throws Exception {
        expectInvalid("/control-panels/stack",
                "{\"channels\": [{\"label\": \"Java\", \"level\": 90}, {\"label\": \"Java\", \"level\": 40}]}",
                "labels_unique");
    }

    private void expectInvalid(String path, String body, String field) throws Exception {
        mockMvc.perform(putJson(path, body).header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value(field));
        verifyNoInteractions(controlPanelApplicationService);
    }

    private static MockHttpServletRequestBuilder putJson(String path, String body) {
        return put(path).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static ControlPanelsResponse buildPanel(Integer testsPassing, Integer testsTotal, List<Double> heatmap) {
        return new ControlPanelsResponseBuilder()
                .availability(buildAvailability(AvailabilityLevel.BUSY, 80))
                .stationState(new StationStateResponseBuilder()
                        .project("personal-site")
                        .branch("main")
                        .commitsThisWeek(12)
                        .testsPassing(testsPassing)
                        .testsTotal(testsTotal)
                        .status("succeeded")
                        .build())
                .commitActivity(new CommitActivityResponseBuilder().total(42).heatmap(heatmap).build())
                .stack(new StackResponseBuilder()
                        .channels(List.of(new StackChannelResponseBuilder().label("Java").level(100).build()))
                        .build())
                .build();
    }

    private static AvailabilityResponse buildAvailability(AvailabilityLevel level, int percent) {
        return new AvailabilityResponseBuilder().level(level).percent(percent).build();
    }

    private static StackResponse buildStack(String firstLabel, String secondLabel) {
        return new StackResponseBuilder()
                .channels(List.of(
                        new StackChannelResponseBuilder().label(firstLabel).level(70).build(),
                        new StackChannelResponseBuilder().label(secondLabel).level(100).build()))
                .build();
    }
}

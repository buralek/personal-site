package buralek.site.backend.hobbies.application.controller;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.hobbies.application.dto.HobbiesResponse;
import buralek.site.backend.hobbies.application.dto.HobbiesResponseBuilder;
import buralek.site.backend.hobbies.application.dto.HobbyRequest;
import buralek.site.backend.hobbies.application.dto.HobbyRequestBuilder;
import buralek.site.backend.hobbies.application.dto.HobbyResponse;
import buralek.site.backend.hobbies.application.dto.HobbyResponseBuilder;
import buralek.site.backend.hobbies.application.dto.SavedHobbyResultBuilder;
import buralek.site.backend.hobbies.application.service.HobbyApplicationService;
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

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs, so the GET tests also prove that reads need no
// token, and the write tests prove that writes do.
@WebMvcTest(HobbiesController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=" + HobbiesControllerTest.TOKEN)
class HobbiesControllerTest {

    static final String TOKEN = "test-admin-token-0123456789abcdef";
    private static final String BEARER = "Bearer " + TOKEN;

    // Literal snake_case keys: a request built from an object would hide a
    // lost naming strategy.
    private static final String VALID_REQUEST = """
            {
              "name": "CHESS",
              "full_name": "Knight",
              "myth": "A test hobby.",
              "right_ascension": "02h 15m",
              "magnitude": 3.0,
              "sort_order": 0
            }
            """;

    // STRICT comparison: "magnitude" must be a JSON number and no "number" key
    // may appear.
    private static final String CHESS_RESPONSE = """
            {
              "id": "chess",
              "sort_order": 0,
              "name": "CHESS",
              "full_name": "Knight",
              "myth": "A test hobby.",
              "right_ascension": "02h 15m",
              "magnitude": 3.0
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HobbyApplicationService hobbyApplicationService;

    @Test
    @DisplayName("WHEN calling GET /hobbies without a token, THEN 200 with every hobby in order and snake_case keys")
    void getHobbies1() throws Exception {
        HobbiesResponse response = new HobbiesResponseBuilder()
                .hobbies(List.of(
                        buildHobbyResponse("board-games", 1, 2.4),
                        buildHobbyResponse("cycling", 2, -0.5)))
                .build();
        when(hobbyApplicationService.getHobbies()).thenReturn(response);

        // STRICT: literal keys, array order and no extra fields, so no
        // "number" key slips onto the wire.
        mockMvc.perform(get("/hobbies"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "hobbies": [
                            {
                              "id": "board-games",
                              "sort_order": 1,
                              "name": "BOARD-GAMES-NAME",
                              "full_name": "board-games-full-name",
                              "myth": "board-games-myth",
                              "right_ascension": "03h 47m",
                              "magnitude": 2.4
                            },
                            {
                              "id": "cycling",
                              "sort_order": 2,
                              "name": "CYCLING-NAME",
                              "full_name": "cycling-full-name",
                              "myth": "cycling-myth",
                              "right_ascension": "03h 47m",
                              "magnitude": -0.5
                            }
                          ]
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.hobbies[0].magnitude").isNumber())
                .andExpect(jsonPath("$.hobbies[0].number").doesNotExist());
    }

    @Test
    @DisplayName("WHEN no hobbies exist, THEN 200 with an empty hobbies array, not a bare array")
    void getHobbies2() throws Exception {
        when(hobbyApplicationService.getHobbies())
                .thenReturn(new HobbiesResponseBuilder().hobbies(List.of()).build());

        mockMvc.perform(get("/hobbies"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        { "hobbies": [] }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling GET /hobbies/{hobby-id} without a token, THEN 200 with the hobby")
    void getHobby1() throws Exception {
        when(hobbyApplicationService.getHobby("chess")).thenReturn(buildChessResponse());

        mockMvc.perform(get("/hobbies/chess"))
                .andExpect(status().isOk())
                .andExpect(content().json(CHESS_RESPONSE, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.magnitude").isNumber());
    }

    @Test
    @DisplayName("WHEN no hobby has the id, THEN 404 as problem+json with the fixed detail")
    void getHobby2() throws Exception {
        when(hobbyApplicationService.getHobby("missing")).thenThrow(new ResourceNotFoundException("hobby", "missing"));

        mockMvc.perform(get("/hobbies/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("The requested resource does not exist."));
    }

    @Test
    @DisplayName("WHEN the path id breaks the pattern, THEN 400 naming hobby-id and the service is not called")
    void getHobby3() throws Exception {
        mockMvc.perform(get("/hobbies/Bad_Id"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("hobby-id"));
        verifyNoInteractions(hobbyApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with the token for a new id, THEN 201 with an absolute Location and the stored hobby")
    void putHobby1() throws Exception {
        when(hobbyApplicationService.putHobby("chess", buildChessRequest()))
                .thenReturn(new SavedHobbyResultBuilder().hobby(buildChessResponse()).created(true).build());

        mockMvc.perform(put("/hobbies/chess")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/hobbies/chess"))
                .andExpect(content().json(CHESS_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT with the token for an existing id, THEN 200 without a Location header")
    void putHobby2() throws Exception {
        when(hobbyApplicationService.putHobby("chess", buildChessRequest()))
                .thenReturn(new SavedHobbyResultBuilder().hobby(buildChessResponse()).created(false).build());

        mockMvc.perform(put("/hobbies/chess")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(content().json(CHESS_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT without a token, THEN 401 as problem+json with WWW-Authenticate: Bearer")
    void putHobby3() throws Exception {
        mockMvc.perform(put("/hobbies/chess")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
        verifyNoInteractions(hobbyApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with a wrong token, THEN 401 and the service is not called")
    void putHobby4() throws Exception {
        mockMvc.perform(put("/hobbies/chess")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token-0123456789abcdefghijkl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(hobbyApplicationService);
    }

    @Test
    @DisplayName("WHEN the body lacks magnitude, THEN 400 naming magnitude and the service is not called")
    void putHobby5() throws Exception {
        String request = VALID_REQUEST.replace("\"magnitude\": 3.0,", "");

        mockMvc.perform(put("/hobbies/chess")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("magnitude"));
        verifyNoInteractions(hobbyApplicationService);
    }

    @Test
    @DisplayName("WHEN right_ascension breaks the pattern, THEN 400 naming the field in snake_case")
    void putHobby6() throws Exception {
        String request = VALID_REQUEST.replace("02h 15m", "later");

        mockMvc.perform(put("/hobbies/chess")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("right_ascension"));
        verifyNoInteractions(hobbyApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with a path id that breaks the pattern, THEN 400 naming hobby-id")
    void putHobby7() throws Exception {
        mockMvc.perform(put("/hobbies/Bad_Id")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("hobby-id"));
        verifyNoInteractions(hobbyApplicationService);
    }

    // The controller has no "known or unknown" branch: the service decides, and
    // HobbyServiceTest covers both ids.
    @Test
    @DisplayName("WHEN calling DELETE with the token, THEN 204 with no body and the service deletes the id")
    void deleteHobby1() throws Exception {
        mockMvc.perform(delete("/hobbies/chess")
                        .header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(hobbyApplicationService).deleteHobby("chess");
    }

    @Test
    @DisplayName("WHEN calling DELETE without a token, THEN 401 and the service is not called")
    void deleteHobby2() throws Exception {
        mockMvc.perform(delete("/hobbies/chess"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(hobbyApplicationService);
    }

    private static HobbyRequest buildChessRequest() {
        return new HobbyRequestBuilder()
                .name("CHESS")
                .fullName("Knight")
                .myth("A test hobby.")
                .rightAscension("02h 15m")
                .magnitude(3.0)
                .sortOrder(0)
                .build();
    }

    private static HobbyResponse buildChessResponse() {
        return new HobbyResponseBuilder()
                .id("chess")
                .sortOrder(0)
                .name("CHESS")
                .fullName("Knight")
                .myth("A test hobby.")
                .rightAscension("02h 15m")
                .magnitude(3.0)
                .build();
    }

    private static HobbyResponse buildHobbyResponse(String id, int sortOrder, double magnitude) {
        return new HobbyResponseBuilder()
                .id(id)
                .sortOrder(sortOrder)
                .name(id.toUpperCase() + "-NAME")
                .fullName(id + "-full-name")
                .myth(id + "-myth")
                .rightAscension("03h 47m")
                .magnitude(magnitude)
                .build();
    }
}

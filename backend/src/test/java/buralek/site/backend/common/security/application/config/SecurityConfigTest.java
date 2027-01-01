package buralek.site.backend.common.security.application.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The docs paths are under test; ContactsControllerTest covers the contact
// routes in the same chain. The slice loads no controller and no springdoc, so
// a request that security lets through answers 404 instead of the page.
@WebMvcTest(useDefaultFilters = false)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=test-admin-token-0123456789abcdef")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("WHEN reading the Swagger UI without a token, THEN security lets it through")
    void securityFilterChain1() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("WHEN reading the spec without a token, THEN security lets it through")
    void securityFilterChain2() throws Exception {
        mockMvc.perform(get("/openapi"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("WHEN writing to a docs path without a token, THEN 401: only reads are open")
    void securityFilterChain3() throws Exception {
        mockMvc.perform(post("/openapi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("WHEN reading the old versioned spec path, THEN 401: it is not on the allowlist")
    void securityFilterChain4() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("WHEN asking with HEAD for the CV without a token, THEN security lets it through")
    void securityFilterChain5() throws Exception {
        mockMvc.perform(head("/cvs"))
                .andExpect(status().isNotFound());
    }
}

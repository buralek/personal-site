package buralek.site.backend.common.application.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// No controllers and no advice: the filter is under test, not any route. Loading
// the app's controllers would also demand their services as beans.
@WebMvcTest(useDefaultFilters = false)
@Import(CorsConfig.class)
@TestPropertySource(properties = "site.cors.allowed-origins=" + CorsConfigTest.ALLOWED_ORIGIN)
class CorsConfigTest {

    static final String ALLOWED_ORIGIN = "http://site.test";
    private static final String OTHER_ORIGIN = "http://evil.test";

    // Property validation runs in its own context: the slice above can only start
    // with a valid origin list.
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(CorsConfig.class);

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("WHEN a preflight comes from the allowed origin, THEN 200 with the origin echoed and a one-hour max age")
    void corsFilter1() throws Exception {
        mockMvc.perform(options("/contacts")
                        .header("Origin", ALLOWED_ORIGIN)
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ALLOWED_ORIGIN))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
    }

    @Test
    @DisplayName("WHEN a preflight comes from any other origin, THEN 403 and no allow-origin header")
    void corsFilter2() throws Exception {
        mockMvc.perform(options("/contacts")
                        .header("Origin", OTHER_ORIGIN)
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    @DisplayName("WHEN a request from the allowed origin hits no handler, THEN 404 still carries the allow-origin header")
    void corsFilter3() throws Exception {
        mockMvc.perform(get("/unmapped")
                        .header("Origin", ALLOWED_ORIGIN))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Access-Control-Allow-Origin", ALLOWED_ORIGIN));
    }

    @Test
    @DisplayName("WHEN the allowed origins are empty, THEN the context fails naming allowedOrigins")
    void corsProperties1() {
        contextRunner
                .withPropertyValues("site.cors.allowed-origins=")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .rootCause()
                            .hasMessageContaining("allowedOrigins");
                });
    }

    @Test
    @DisplayName("WHEN the allowed origins contain a wildcard, THEN the context fails")
    void corsProperties2() {
        contextRunner
                .withPropertyValues("site.cors.allowed-origins=*")
                .run(context -> assertThat(context).hasFailed());
    }
}

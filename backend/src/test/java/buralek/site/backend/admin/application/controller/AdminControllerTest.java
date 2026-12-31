package buralek.site.backend.admin.application.controller;

import buralek.site.backend.admin.application.service.AdminApplicationService;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs, so these tests also prove who may call /admin.
@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=" + AdminControllerTest.TOKEN)
class AdminControllerTest {

    static final String TOKEN = "test-admin-token-0123456789abcdef";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminApplicationService adminApplicationService;

    @Test
    @DisplayName("WHEN the owner calls DELETE /admin/caches, THEN 204 without a body and the caches are cleared")
    void deleteCaches1() throws Exception {
        mockMvc.perform(delete("/admin/caches").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(adminApplicationService).clearCaches();
    }

    @Test
    @DisplayName("WHEN calling DELETE /admin/caches without a token, THEN 401 and nothing is cleared")
    void deleteCaches2() throws Exception {
        mockMvc.perform(delete("/admin/caches"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminApplicationService);
    }

    @Test
    @DisplayName("WHEN reading an /admin path without a token, THEN 401: no admin route is public")
    void deleteCaches3() throws Exception {
        mockMvc.perform(get("/admin/caches"))
                .andExpect(status().isUnauthorized());
    }
}

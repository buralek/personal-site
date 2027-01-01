package buralek.site.backend.cvs.application.controller;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.cvs.application.service.CvApplicationService;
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

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs, so the GET and HEAD tests also prove that
// reads need no token, and the write tests prove that writes do.
@WebMvcTest(CvsController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=" + CvsControllerTest.TOKEN)
class CvsControllerTest {

    static final String TOKEN = "test-admin-token-0123456789abcdef";
    private static final String BEARER = "Bearer " + TOKEN;
    private static final byte[] PDF = "%PDF-test".getBytes(StandardCharsets.US_ASCII);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CvApplicationService cvApplicationService;

    @Test
    @DisplayName("WHEN a CV is stored, THEN GET answers 200 with the PDF as a named attachment")
    void getCv1() throws Exception {
        when(cvApplicationService.getCv()).thenReturn(PDF);

        mockMvc.perform(get("/cvs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"Aleksandr-Burashnikov-CV.pdf\""))
                .andExpect(content().bytes(PDF));
    }

    @Test
    @DisplayName("WHEN no CV is stored, THEN GET answers 404 as problem+json")
    void getCv2() throws Exception {
        when(cvApplicationService.getCv()).thenThrow(new ResourceNotFoundException("cv", "current"));

        mockMvc.perform(get("/cvs"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("WHEN a CV is stored, THEN HEAD answers 200 without a token")
    void getCv3() throws Exception {
        when(cvApplicationService.getCv()).thenReturn(PDF);

        mockMvc.perform(head("/cvs"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("WHEN no CV is stored, THEN HEAD answers 404")
    void getCv4() throws Exception {
        when(cvApplicationService.getCv()).thenThrow(new ResourceNotFoundException("cv", "current"));

        mockMvc.perform(head("/cvs"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("WHEN uploading the first CV, THEN 201 with a Location header and no body")
    void putCv1() throws Exception {
        when(cvApplicationService.putCv(PDF)).thenReturn(true);

        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_PDF)
                        .content(PDF))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/cvs"))
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("WHEN replacing the CV, THEN 200 without a Location header or a body")
    void putCv2() throws Exception {
        when(cvApplicationService.putCv(PDF)).thenReturn(false);

        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_PDF)
                        .content(PDF))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("WHEN uploading without a token, THEN 401 and nothing is stored")
    void putCv3() throws Exception {
        mockMvc.perform(put("/cvs")
                        .contentType(MediaType.APPLICATION_PDF)
                        .content(PDF))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(cvApplicationService);
    }

    @Test
    @DisplayName("WHEN the bytes are not a PDF, THEN 400 names the file and nothing is stored")
    void putCv4() throws Exception {
        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_PDF)
                        .content("plain text"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("file"))
                .andExpect(jsonPath("$.errors[0].message").value("must be a PDF file"));

        verifyNoInteractions(cvApplicationService);
    }

    @Test
    @DisplayName("WHEN the PDF is one byte over the limit, THEN 400 and nothing is stored")
    void putCv5() throws Exception {
        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_PDF)
                        .content(Arrays.copyOf(PDF, CvsController.MAX_FILE_BYTES + 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("file"));

        verifyNoInteractions(cvApplicationService);
    }

    @Test
    @DisplayName("WHEN the PDF is exactly at the limit, THEN it is stored")
    void putCv6() throws Exception {
        byte[] largest = Arrays.copyOf(PDF, CvsController.MAX_FILE_BYTES);
        when(cvApplicationService.putCv(largest)).thenReturn(true);

        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_PDF)
                        .content(largest))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("WHEN the body is empty, THEN 400 and nothing is stored")
    void putCv7() throws Exception {
        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_PDF))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cvApplicationService);
    }

    @Test
    @DisplayName("WHEN the content type is not application/pdf, THEN 415 and nothing is stored")
    void putCv8() throws Exception {
        mockMvc.perform(put("/cvs")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .content(PDF))
                .andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(cvApplicationService);
    }

    @Test
    @DisplayName("WHEN deleting the CV, THEN 204")
    void deleteCv1() throws Exception {
        mockMvc.perform(delete("/cvs").header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isNoContent());

        verify(cvApplicationService).deleteCv();
    }

    @Test
    @DisplayName("WHEN deleting without a token, THEN 401 and nothing is deleted")
    void deleteCv2() throws Exception {
        mockMvc.perform(delete("/cvs"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(cvApplicationService);
    }
}

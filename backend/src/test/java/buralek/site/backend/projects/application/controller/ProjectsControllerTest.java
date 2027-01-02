package buralek.site.backend.projects.application.controller;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.projects.application.dto.ProjectRequest;
import buralek.site.backend.projects.application.dto.ProjectRequestBuilder;
import buralek.site.backend.projects.application.dto.ProjectResponse;
import buralek.site.backend.projects.application.dto.ProjectResponseBuilder;
import buralek.site.backend.projects.application.dto.ProjectsResponse;
import buralek.site.backend.projects.application.dto.ProjectsResponseBuilder;
import buralek.site.backend.projects.application.dto.SavedProjectResultBuilder;
import buralek.site.backend.projects.application.service.ProjectApplicationService;
import buralek.site.backend.projects.domain.model.ProjectState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
@WebMvcTest(ProjectsController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=" + ProjectsControllerTest.TOKEN)
class ProjectsControllerTest {

    static final String TOKEN = "test-admin-token-0123456789abcdef";
    private static final String BEARER = "Bearer " + TOKEN;

    // Literal snake_case keys: a request built from an object would hide a
    // lost naming strategy. A running project, so year_to is an explicit null.
    private static final String VALID_REQUEST = """
            {
              "building_id": "warehouse",
              "facility_type": "TEST LAB · TYPE-X",
              "short_label": "TEST LAB",
              "name": "Test Lab",
              "state": "ON_RECONSTRUCTION",
              "site_url": null,
              "summary": "A test project.",
              "year_from": 2026,
              "year_to": null,
              "company": "Self",
              "company_url": null,
              "position": "Owner",
              "stack": ["Java", "Kafka"],
              "sort_order": 0
            }
            """;

    // STRICT comparison: "year_to", "site_url" and "company_url" must be
    // present as null, "stack" must be an array, and no "number" key may appear.
    private static final String TEST_LAB_RESPONSE = """
            {
              "url": "test-lab",
              "sort_order": 0,
              "building_id": "warehouse",
              "facility_type": "TEST LAB · TYPE-X",
              "short_label": "TEST LAB",
              "name": "Test Lab",
              "state": "ON_RECONSTRUCTION",
              "site_url": null,
              "summary": "A test project.",
              "year_from": 2026,
              "year_to": null,
              "company": "Self",
              "company_url": null,
              "position": "Owner",
              "stack": ["Java", "Kafka"]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectApplicationService projectApplicationService;

    @Test
    @DisplayName("WHEN calling GET /projects without a token, THEN 200 with every project in order and snake_case keys")
    void getProjects1() throws Exception {
        ProjectsResponse response = new ProjectsResponseBuilder()
                .projects(List.of(
                        buildProjectResponse("bank-cards-delivery", 1, ProjectState.ON_RECONSTRUCTION, 2021,
                                null, "https://andersenlab.com/"),
                        buildProjectResponse("personal-site", 2, ProjectState.SHIPPING, null,
                                "https://github.com/buralek/personal-site", null)))
                .build();
        when(projectApplicationService.getProjects()).thenReturn(response);

        // STRICT: literal keys, array order and no extra fields, so no
        // "number" key slips onto the wire.
        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "projects": [
                            {
                              "url": "bank-cards-delivery",
                              "sort_order": 1,
                              "building_id": "bank-cards-delivery-building",
                              "facility_type": "BANK-CARDS-DELIVERY · TYPE-X",
                              "short_label": "BANK-CARDS-DELIVERY",
                              "name": "bank-cards-delivery-name",
                              "state": "ON_RECONSTRUCTION",
                              "site_url": null,
                              "summary": "bank-cards-delivery-summary",
                              "year_from": 2020,
                              "year_to": 2021,
                              "company": "bank-cards-delivery-company",
                              "company_url": "https://andersenlab.com/",
                              "position": "bank-cards-delivery-position",
                              "stack": ["Java", "Spring"]
                            },
                            {
                              "url": "personal-site",
                              "sort_order": 2,
                              "building_id": "personal-site-building",
                              "facility_type": "PERSONAL-SITE · TYPE-X",
                              "short_label": "PERSONAL-SITE",
                              "name": "personal-site-name",
                              "state": "SHIPPING",
                              "site_url": "https://github.com/buralek/personal-site",
                              "summary": "personal-site-summary",
                              "year_from": 2020,
                              "year_to": null,
                              "company": "personal-site-company",
                              "company_url": null,
                              "position": "personal-site-position",
                              "stack": ["Java", "Spring"]
                            }
                          ]
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.projects[0].year_to").isNumber())
                .andExpect(jsonPath("$.projects[1].year_to").value((Object) null))
                .andExpect(jsonPath("$.projects[0].stack").isArray())
                .andExpect(jsonPath("$.projects[0].number").doesNotExist());
    }

    @Test
    @DisplayName("WHEN no projects exist, THEN 200 with an empty projects array, not a bare array")
    void getProjects2() throws Exception {
        when(projectApplicationService.getProjects())
                .thenReturn(new ProjectsResponseBuilder().projects(List.of()).build());

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        { "projects": [] }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling GET /projects/{project-id} without a token, THEN 200 with the project")
    void getProject1() throws Exception {
        when(projectApplicationService.getProject("test-lab")).thenReturn(buildTestLabResponse());

        mockMvc.perform(get("/projects/test-lab"))
                .andExpect(status().isOk())
                .andExpect(content().json(TEST_LAB_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN no project has the url, THEN 404 as problem+json with the fixed detail")
    void getProject2() throws Exception {
        when(projectApplicationService.getProject("missing"))
                .thenThrow(new ResourceNotFoundException("project", "missing"));

        mockMvc.perform(get("/projects/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("The requested resource does not exist."));
    }

    @Test
    @DisplayName("WHEN the path id breaks the pattern, THEN 400 naming project-id and the service is not called")
    void getProject3() throws Exception {
        mockMvc.perform(get("/projects/Bad_Id"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("project-id"));
        verifyNoInteractions(projectApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with the token for a new url, THEN 201 with an absolute Location and the stored project")
    void putProject1() throws Exception {
        when(projectApplicationService.putProject("test-lab", buildTestLabRequest()))
                .thenReturn(new SavedProjectResultBuilder().project(buildTestLabResponse()).created(true).build());

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/projects/test-lab"))
                .andExpect(content().json(TEST_LAB_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT with the token for an existing url, THEN 200 without a Location header")
    void putProject2() throws Exception {
        when(projectApplicationService.putProject("test-lab", buildTestLabRequest()))
                .thenReturn(new SavedProjectResultBuilder().project(buildTestLabResponse()).created(false).build());

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(content().json(TEST_LAB_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT without a token, THEN 401 as problem+json with WWW-Authenticate: Bearer")
    void putProject3() throws Exception {
        mockMvc.perform(put("/projects/test-lab")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
        verifyNoInteractions(projectApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with a wrong token, THEN 401 and the service is not called")
    void putProject4() throws Exception {
        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token-0123456789abcdefghijkl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(projectApplicationService);
    }

    @Test
    @DisplayName("WHEN the body lacks state, THEN 400 naming state and the service is not called")
    void putProject5() throws Exception {
        String request = VALID_REQUEST.replace("\"state\": \"ON_RECONSTRUCTION\",", "");

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("state"));
        verifyNoInteractions(projectApplicationService);
    }

    // Jackson rejects the value while it reads the body, before validation
    // runs, so the problem carries no errors list.
    @Test
    @DisplayName("WHEN state is not one of the three values, THEN 400 as problem+json and the service is not called")
    void putProject6() throws Exception {
        String request = VALID_REQUEST.replace("\"ON_RECONSTRUCTION\"", "\"BUILDING\"");

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(projectApplicationService);
    }

    // The two values the API once accepted. A client that still sends one must
    // get an error, not a stored project.
    @ParameterizedTest
    @ValueSource(strings = {"EXPERIMENT", "ARCHIVED"})
    @DisplayName("WHEN state is a removed value, THEN 400 as problem+json and the service is not called")
    void putProject7(String removedState) throws Exception {
        String request = VALID_REQUEST.replace("ON_RECONSTRUCTION", removedState);

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(projectApplicationService);
    }

    @Test
    @DisplayName("WHEN year_to is before year_from, THEN 400 naming the rule and the service is not called")
    void putProject8() throws Exception {
        String request = VALID_REQUEST.replace("\"year_to\": null", "\"year_to\": 2020");

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("year_to_not_before_year_from"));
        verifyNoInteractions(projectApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with a path id that breaks the pattern, THEN 400 naming project-id")
    void putProject9() throws Exception {
        mockMvc.perform(put("/projects/Bad_Id")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("project-id"));
        verifyNoInteractions(projectApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with an empty stack, THEN the request is accepted")
    void putProject10() throws Exception {
        ProjectRequest request = new ProjectRequestBuilder()
                .from(buildTestLabRequest())
                .stack(List.of())
                .build();
        when(projectApplicationService.putProject("test-lab", request))
                .thenReturn(new SavedProjectResultBuilder().project(buildTestLabResponse()).created(true).build());

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST.replace("[\"Java\", \"Kafka\"]", "[]")))
                .andExpect(status().isCreated());
        verify(projectApplicationService).putProject("test-lab", request);
    }

    @Test
    @DisplayName("WHEN calling PUT with a site_url and a company_url, THEN both reach the service")
    void putProject11() throws Exception {
        ProjectRequest request = new ProjectRequestBuilder()
                .from(buildTestLabRequest())
                .siteUrl("https://github.com/buralek/personal-site")
                .companyUrl("https://jobs.picnic.app/en/about-picnic")
                .build();
        when(projectApplicationService.putProject("test-lab", request))
                .thenReturn(new SavedProjectResultBuilder().project(buildTestLabResponse()).created(true).build());

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST
                                .replace("\"site_url\": null",
                                        "\"site_url\": \"https://github.com/buralek/personal-site\"")
                                .replace("\"company_url\": null",
                                        "\"company_url\": \"https://jobs.picnic.app/en/about-picnic\"")))
                .andExpect(status().isCreated());
        verify(projectApplicationService).putProject("test-lab", request);
    }

    // The FE puts this value in a link, so a script URL must never be stored.
    @ParameterizedTest
    @ValueSource(strings = {"javascript:alert(1)", "www.picnic.app", ""})
    @DisplayName("WHEN company_url is not an http(s) URL, THEN 400 naming company_url and the service is not called")
    void putProject12(String companyUrl) throws Exception {
        String request = VALID_REQUEST.replace("\"company_url\": null", "\"company_url\": \"" + companyUrl + "\"");

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("company_url"));
        verifyNoInteractions(projectApplicationService);
    }

    // The FE puts this value in a link, so a script URL must never be stored.
    @ParameterizedTest
    @ValueSource(strings = {"javascript:alert(1)", "github.com/buralek", ""})
    @DisplayName("WHEN site_url is not an http(s) URL, THEN 400 naming site_url and the service is not called")
    void putProject13(String siteUrl) throws Exception {
        String request = VALID_REQUEST.replace("\"site_url\": null", "\"site_url\": \"" + siteUrl + "\"");

        mockMvc.perform(put("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("site_url"));
        verifyNoInteractions(projectApplicationService);
    }

    // The controller has no "known or unknown" branch: the service decides, and
    // ProjectServiceTest covers both urls.
    @Test
    @DisplayName("WHEN calling DELETE with the token, THEN 204 with no body and the service deletes the url")
    void deleteProject1() throws Exception {
        mockMvc.perform(delete("/projects/test-lab")
                        .header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(projectApplicationService).deleteProject("test-lab");
    }

    @Test
    @DisplayName("WHEN calling DELETE without a token, THEN 401 and the service is not called")
    void deleteProject2() throws Exception {
        mockMvc.perform(delete("/projects/test-lab"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(projectApplicationService);
    }

    private static ProjectRequest buildTestLabRequest() {
        return new ProjectRequestBuilder()
                .buildingId("warehouse")
                .facilityType("TEST LAB · TYPE-X")
                .shortLabel("TEST LAB")
                .name("Test Lab")
                .state(ProjectState.ON_RECONSTRUCTION)
                .summary("A test project.")
                .yearFrom(2026)
                .yearTo(null)
                .company("Self")
                .companyUrl(null)
                .position("Owner")
                .stack(List.of("Java", "Kafka"))
                .sortOrder(0)
                .build();
    }

    private static ProjectResponse buildTestLabResponse() {
        return new ProjectResponseBuilder()
                .url("test-lab")
                .sortOrder(0)
                .buildingId("warehouse")
                .facilityType("TEST LAB · TYPE-X")
                .shortLabel("TEST LAB")
                .name("Test Lab")
                .state(ProjectState.ON_RECONSTRUCTION)
                .summary("A test project.")
                .yearFrom(2026)
                .yearTo(null)
                .company("Self")
                .companyUrl(null)
                .position("Owner")
                .stack(List.of("Java", "Kafka"))
                .build();
    }

    private static ProjectResponse buildProjectResponse(String url, int sortOrder, ProjectState state, Integer yearTo,
                                                        String siteUrl, String companyUrl) {
        return new ProjectResponseBuilder()
                .url(url)
                .sortOrder(sortOrder)
                .buildingId(url + "-building")
                .facilityType(url.toUpperCase() + " · TYPE-X")
                .shortLabel(url.toUpperCase())
                .name(url + "-name")
                .state(state)
                .siteUrl(siteUrl)
                .summary(url + "-summary")
                .yearFrom(2020)
                .yearTo(yearTo)
                .company(url + "-company")
                .companyUrl(companyUrl)
                .position(url + "-position")
                .stack(List.of("Java", "Spring"))
                .build();
    }
}

package buralek.site.backend.cvs.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.cvs.application.service.CvApplicationService;
import buralek.site.backend.cvs.application.validation.PdfFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Serves {@code /cvs}, at the root of the API host: no {@code /api} prefix
 * and no version segment.
 *
 * <p>The station has one CV, so the path has no id. The body is the PDF
 * itself, not JSON.
 *
 * <p>Reads are public. {@code PUT} and {@code DELETE} need the owner's bearer
 * token, which {@link SecurityConfig} enforces before a request gets here.
 *
 * <p>No class-level {@code @Validated}: it would switch off Spring MVC's own
 * parameter validation, and an invalid file would then end as a {@code 500}
 * instead of a {@code 400}.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "CVs", description = "The owner's CV, one PDF file.")
public class CvsController {

    static final int MAX_FILE_BYTES = 5 * 1024 * 1024;

    /** The name a visitor's browser saves the file under. */
    private static final String DOWNLOAD_NAME = "Aleksandr-Burashnikov-CV.pdf";

    private final CvApplicationService cvApplicationService;

    /**
     * Also answers {@code HEAD}, which Spring MVC maps to every {@code GET}.
     * The FE asks with it whether a CV exists.
     *
     * <p>{@code attachment} makes the browser download the file. The FE is
     * another origin, where a link's own {@code download} attribute is ignored.
     */
    @GetMapping(path = "/cvs", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Download the CV", description = "Answers 404 when no CV is stored.")
    @ApiResponse(responseCode = "200", description = "The PDF file", content = @Content(
            mediaType = MediaType.APPLICATION_PDF_VALUE, schema = @Schema(type = "string", format = "binary")))
    public ResponseEntity<byte[]> getCv() {
        ContentDisposition disposition = ContentDisposition.attachment().filename(DOWNLOAD_NAME).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(cvApplicationService.getCv());
    }

    /** An empty body never gets here: Spring MVC answers it with {@code 400}. */
    @PutMapping(path = "/cvs", consumes = MediaType.APPLICATION_PDF_VALUE)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Upload or replace the CV",
            description = "Takes a PDF file of at most 5 MB. Answers 201 with a Location header when no CV was "
                    + "stored, 200 when it replaced one. Neither answer has a body.",
            // Spelled out, because binary is what makes the Swagger UI offer a file picker.
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(
                    mediaType = MediaType.APPLICATION_PDF_VALUE,
                    schema = @Schema(type = "string", format = "binary"))))
    public ResponseEntity<Void> putCv(@RequestBody @Size(max = MAX_FILE_BYTES) @PdfFile byte[] file) {
        if (cvApplicationService.putCv(file)) {
            return ResponseEntity
                    .created(ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUri())
                    .build();
        }
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/cvs")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Delete the CV", description = "Always answers 204, also when no CV is stored.")
    public void deleteCv() {
        cvApplicationService.deleteCv();
    }
}

package buralek.site.backend.admin.application.controller;

import buralek.site.backend.admin.application.service.AdminApplicationService;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves {@code /admin}: operations on the running backend, which belong to
 * no resource. A write to a resource stays in that resource's controller.
 *
 * <p>Every route here needs the owner's bearer token, reads included.
 * {@link SecurityConfig} enforces it before a request gets here, because no
 * {@code /admin} route is on its public list.
 */
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
@Tag(name = "Admin", description = "The owner's operations on the running backend.")
public class AdminController {

    private final AdminApplicationService adminApplicationService;

    @DeleteMapping("/admin/caches")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Clear every cache",
            description = "Answers 204, also when the caches were already empty. The next read of the control panel "
                    + "calls GitHub again.")
    public void deleteCaches() {
        adminApplicationService.clearCaches();
    }
}

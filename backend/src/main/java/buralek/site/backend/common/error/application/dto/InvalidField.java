package buralek.site.backend.common.error.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

/**
 * One entry of a {@code 400} response's {@code errors} list.
 *
 * <p>The message comes from the failed constraint, such as
 * {@code must not be blank}. It never echoes the submitted value.
 *
 * @param field   the field as the client sent it: a snake_case body property
 *                or a path parameter name
 * @param message what the field breaks
 */
@Value.Builder
@Schema(description = "One invalid field of a rejected request.")
public record InvalidField(
        @Schema(description = "The field as the client sent it.", example = "high_priority")
        String field,

        @Schema(description = "What the field breaks.", example = "must not be null")
        String message) {
}

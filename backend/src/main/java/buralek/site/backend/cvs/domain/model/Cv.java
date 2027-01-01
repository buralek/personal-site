package buralek.site.backend.cvs.domain.model;

import org.immutables.value.Value;

/**
 * The owner's CV. The station holds one at most, so it has no id.
 *
 * <p>Build instances with {@code new CvBuilder()}. The builder rejects a
 * missing attribute; the record constructor does not.
 *
 * <p>Two instances are equal only when they share the same array, because a
 * record compares an array by reference. Compare {@code content()} instead.
 *
 * @param content the PDF file, byte for byte as the owner uploaded it
 */
@Value.Builder
public record Cv(byte[] content) {
}

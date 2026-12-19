package buralek.site.backend.hobbies.domain.model;

import org.immutables.value.Value;

/**
 * One of the owner's hobbies, charted as a constellation.
 *
 * <p>Carries no display number. Each client numbers hobbies by their position
 * in the list.
 *
 * <p>Build instances with {@code new HobbyBuilder()}. The builder rejects a
 * missing attribute; the record constructor does not.
 *
 * @param id             stable key, such as {@code reading}; a client may draw
 *                       an id it does not know over an empty sky
 * @param sortOrder      position in the list readers see; two hobbies may share one
 * @param name           short name, such as {@code READING}
 * @param fullName       the sub-name under the hobby's name
 * @param myth           the constellation's figure and its one-line story
 * @param rightAscension the chart coordinate, such as {@code 02h 15m}
 * @param magnitude      brightness; a lower value is brighter
 */
@Value.Builder
public record Hobby(
        String id,
        int sortOrder,
        String name,
        String fullName,
        String myth,
        String rightAscension,
        double magnitude) {
}

package buralek.site.backend.projects.domain.model;

import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * One of the owner's projects, drawn as a facility on the station map.
 *
 * <p>Carries no display number. Each client numbers projects by their
 * position in the list.
 *
 * <p>Build instances with {@code new ProjectBuilder()}. The builder rejects a
 * missing attribute, except {@code siteUrl}, {@code yearTo} and
 * {@code companyUrl}; the record constructor does not.
 *
 * @param url          stable key and path segment, such as {@code order-entry}
 * @param sortOrder    position in the list readers see; two projects may share one
 * @param buildingId   which structure a client draws; the backend does not
 *                     know the client's building catalog
 * @param facilityType what kind of structure it is
 * @param shortLabel   the map tag's short name
 * @param name         the project's full name
 * @param state        how much of the project exists on this website
 * @param siteUrl      where the project lives when it lives outside this
 *                     website, or {@code null}
 * @param summary      one or two sentences on what the project does
 * @param yearFrom     first year of work
 * @param yearTo       last year of work, or {@code null} while the project
 *                     still runs
 * @param company      the company it was built at
 * @param companyUrl   the company's website, or {@code null} when it has none
 * @param position     the role held there
 * @param stack        the technologies used, in display order
 */
@Value.Builder
public record Project(
        String url,
        int sortOrder,
        String buildingId,
        String facilityType,
        String shortLabel,
        String name,
        ProjectState state,
        @Nullable String siteUrl,
        String summary,
        int yearFrom,
        @Nullable Integer yearTo,
        String company,
        @Nullable String companyUrl,
        String position,
        List<String> stack) {

    public Project {
        stack = List.copyOf(stack);
    }
}

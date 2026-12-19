package buralek.site.backend.projects.infrastructure.persistent.repository;

import buralek.site.backend.projects.infrastructure.persistent.entity.ProjectEntity;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data access to the {@code projects} table.
 *
 * <p>Extends the bare {@link Repository} rather than {@code JpaRepository}, so
 * it exposes only the methods the adapter calls. Spring Data implements each
 * one by its name and signature.
 */
public interface ProjectJpaRepository extends Repository<ProjectEntity, String> {

    /** Every row by sort order. Two rows may share a sort order, so the url breaks ties. */
    List<ProjectEntity> findAllByOrderBySortOrderAscUrlAsc();

    Optional<ProjectEntity> findById(String url);

    boolean existsById(String url);

    /**
     * Inserts or replaces the row with the entity's url. The url is assigned,
     * not generated, so Spring Data merges: it reads the row first, then
     * inserts or updates it.
     */
    ProjectEntity save(ProjectEntity entity);

    /** Spring Data ignores a url that matches no row. */
    void deleteById(String url);
}

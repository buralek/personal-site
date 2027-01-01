package buralek.site.backend.cvs.infrastructure.persistent.repository;

import buralek.site.backend.cvs.infrastructure.persistent.entity.CvEntity;
import org.springframework.data.repository.Repository;

import java.util.Optional;

/**
 * Spring Data access to the {@code cvs} table.
 *
 * <p>Extends the bare {@link Repository}, so it exposes only the methods the
 * adapter calls.
 */
public interface CvJpaRepository extends Repository<CvEntity, Short> {

    Optional<CvEntity> findById(Short id);

    /** Counts rows, so it does not load the file. */
    boolean existsById(Short id);

    /**
     * Inserts or replaces the row. The id is assigned, not generated, so
     * Spring Data merges: it reads the row first, then inserts or updates it.
     */
    CvEntity save(CvEntity entity);

    /** Spring Data ignores an id that matches no row. */
    void deleteById(Short id);
}

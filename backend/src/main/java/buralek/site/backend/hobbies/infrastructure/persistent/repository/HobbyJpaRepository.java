package buralek.site.backend.hobbies.infrastructure.persistent.repository;

import buralek.site.backend.hobbies.infrastructure.persistent.entity.HobbyEntity;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data access to the {@code hobbies} table.
 *
 * <p>Extends the bare {@link Repository} rather than {@code JpaRepository}, so
 * it exposes only the methods the adapter calls. Spring Data implements each
 * one by its name and signature.
 */
public interface HobbyJpaRepository extends Repository<HobbyEntity, String> {

    /** Every row by sort order. Two rows may share a sort order, so the id breaks ties. */
    List<HobbyEntity> findAllByOrderBySortOrderAscIdAsc();

    Optional<HobbyEntity> findById(String id);

    boolean existsById(String id);

    /**
     * Inserts or replaces the row with the entity's id. The id is assigned, not
     * generated, so Spring Data merges: it reads the row first, then inserts
     * or updates it.
     */
    HobbyEntity save(HobbyEntity entity);

    /** Spring Data ignores an id that matches no row. */
    void deleteById(String id);
}

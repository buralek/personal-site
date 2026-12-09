package buralek.site.backend.contacts.infrastructure.persistent.repository;

import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data access to the {@code contacts} table.
 *
 * <p>Extends the bare {@link Repository} rather than {@code JpaRepository}, so
 * it exposes only the methods the adapter calls. Spring Data implements each
 * one by its name and signature.
 */
public interface ContactJpaRepository extends Repository<ContactEntity, String> {

    /** Every row by sort order. Two rows may share a sort order, so the id breaks ties. */
    List<ContactEntity> findAllByOrderBySortOrderAscIdAsc();

    Optional<ContactEntity> findById(String id);

    boolean existsById(String id);

    /**
     * Inserts or replaces the row with the entity's id. The id is assigned, not
     * generated, so Spring Data merges: it reads the row first, then inserts
     * or updates it.
     */
    ContactEntity save(ContactEntity entity);

    /** Spring Data ignores an id that matches no row. */
    void deleteById(String id);
}

package buralek.site.backend.contacts.infrastructure.persistent.repository;

import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Spring Data access to the {@code contacts} table.
 *
 * <p>Extends the bare {@link Repository} rather than {@code JpaRepository}, so
 * it exposes no save or delete methods. Flyway is the only writer.
 */
public interface ContactJpaRepository extends Repository<ContactEntity, String> {

    List<ContactEntity> findAllByOrderBySortOrderAsc();
}

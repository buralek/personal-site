package buralek.site.backend.controlpanels.infrastructure.persistent.repository;

import buralek.site.backend.controlpanels.infrastructure.persistent.entity.StackChannelEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Spring Data access to the {@code stack_channels} table.
 *
 * <p>Extends the bare {@link Repository}, so it exposes only the methods the
 * adapter calls.
 */
public interface StackChannelJpaRepository extends Repository<StackChannelEntity, Integer> {

    List<StackChannelEntity> findAllByOrderBySortOrderAsc();

    /**
     * Deletes every row with one SQL statement, sent at once.
     *
     * <p>Removing the entities one by one would not work before an insert in
     * the same transaction: Hibernate flushes inserts before deletes, so a new
     * row would collide with an old one on {@code sort_order} or
     * {@code label}. The automatic flush and clear keep the persistence
     * context in step with the emptied table.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from StackChannelEntity")
    void deleteAllRows();

    <S extends StackChannelEntity> List<S> saveAll(Iterable<S> entities);
}

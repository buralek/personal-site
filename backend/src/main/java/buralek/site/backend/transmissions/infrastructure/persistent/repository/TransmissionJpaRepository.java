package buralek.site.backend.transmissions.infrastructure.persistent.repository;

import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import buralek.site.backend.transmissions.infrastructure.persistent.entity.TransmissionEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data access to the {@code transmissions} table.
 *
 * <p>Extends the bare {@link Repository}, so it exposes only the methods the
 * adapter calls.
 *
 * <p>The sender queries compare {@code lower(reply_to)}, because the table's
 * index holds that expression. Any other spelling would scan the whole table.
 */
public interface TransmissionJpaRepository extends Repository<TransmissionEntity, UUID> {

    @Query("""
            select t.createdAt from TransmissionEntity t
            where t.createdAt > :since
            order by t.createdAt
            """)
    List<Instant> findCreatedAtAfter(@Param("since") Instant since);

    @Query("""
            select t.createdAt from TransmissionEntity t
            where lower(t.replyTo) = lower(:replyTo) and t.createdAt > :since
            order by t.createdAt
            """)
    List<Instant> findSenderCreatedAtAfter(@Param("replyTo") String replyTo, @Param("since") Instant since);

    @Query("""
            select count(t) from TransmissionEntity t
            where lower(t.replyTo) = lower(:replyTo) and t.status <> :excluded
            """)
    long countSenderWithoutStatus(@Param("replyTo") String replyTo, @Param("excluded") TransmissionStatus excluded);

    /**
     * Inserts or replaces the row with the entity's id. The id is assigned, not
     * generated, so Spring Data merges: it reads the row first, then inserts
     * or updates it.
     */
    TransmissionEntity save(TransmissionEntity entity);
}

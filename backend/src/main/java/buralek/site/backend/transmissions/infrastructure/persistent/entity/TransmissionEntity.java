package buralek.site.backend.transmissions.infrastructure.persistent.entity;

import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * One row of the {@code transmissions} table.
 *
 * <p>The entity has no setters. A write replaces the whole row: the adapter
 * builds a new entity with the builder and saves it. No field has a
 * {@code @Column} name, because Spring Boot's physical naming already maps
 * {@code createdAt} to {@code created_at}.
 *
 * <p>The table has a second index, on {@code lower(reply_to)}. JPA cannot
 * declare an index on an expression, so only the migration names it.
 */
@Entity
@Table(name = "transmissions",
        indexes = @Index(name = "transmissions_created_at_idx", columnList = "created_at"))
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TransmissionEntity {

    @Id
    private UUID id;

    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private TransmissionStatus status;

    /** The visitor's e-mail address, as typed. */
    private String replyTo;

    private String subject;
}

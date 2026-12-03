package buralek.site.backend.contacts.infrastructure.persistent.entity;

import buralek.site.backend.contacts.domain.model.ContactState;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * One row of the {@code contacts} table.
 *
 * <p>Read-only: Flyway migrations are the only writer, so Hibernate never
 * tracks changes to these rows. No field has a {@code @Column} name, because
 * Spring Boot's physical naming already maps {@code highPriority} to
 * {@code high_priority}.
 *
 * <p>Hibernate builds rows through the protected no-arg constructor. Tests
 * build them with {@code ContactEntity.builder()}, which names every argument.
 */
@Entity
@Immutable
@Table(name = "contacts")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ContactEntity {

    @Id
    private String id;

    /** Position in the list readers see. Never leaves the infrastructure layer. */
    private int sortOrder;

    private String channel;

    private String label;

    private String href;

    private String hint;

    @Enumerated(EnumType.STRING)
    private ContactState state;

    private boolean highPriority;
}

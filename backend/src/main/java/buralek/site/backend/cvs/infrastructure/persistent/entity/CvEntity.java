package buralek.site.backend.cvs.infrastructure.persistent.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * The one row of the {@code cvs} table.
 *
 * <p>The entity has no setters. A write replaces the whole row: the adapter
 * builds a new entity with the builder and saves it.
 */
@Entity
@Table(name = "cvs")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CvEntity {

    /** The only id the table allows: the station serves one CV. */
    public static final short CV_ID = 1;

    @Id
    private short id;

    /**
     * The PDF file. Never add {@code @Lob}: on Postgres it maps to a large
     * object, and the column is {@code bytea}.
     */
    private byte[] content;
}

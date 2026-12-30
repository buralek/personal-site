package buralek.site.backend.transmissions.infrastructure.persistent.mapper;

import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.infrastructure.persistent.entity.TransmissionEntity;
import org.springframework.stereotype.Component;

/**
 * Maps a domain record to a {@code transmissions} row. One direction only: the
 * domain reads arrival times and counts, never whole rows.
 */
@Component
public class TransmissionEntityMapper {

    public TransmissionEntity toEntity(TransmissionRecord transmissionRecord) {
        return TransmissionEntity.builder()
                .id(transmissionRecord.id())
                .createdAt(transmissionRecord.createdAt())
                .status(transmissionRecord.status())
                .replyTo(transmissionRecord.replyTo())
                .subject(transmissionRecord.subject())
                .build();
    }
}

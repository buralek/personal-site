package buralek.site.backend.transmissions.infrastructure.persistent.mapper;

import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.domain.model.TransmissionRecordBuilder;
import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import buralek.site.backend.transmissions.infrastructure.persistent.entity.TransmissionEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransmissionEntityMapperTest {

    private static final UUID ID = UUID.fromString("0b9f6c1e-3f5d-4a52-9d53-6f1f4f0f7a11");
    private static final Instant CREATED_AT = Instant.parse("2026-12-30T12:00:00Z");

    private final TransmissionEntityMapper transmissionEntityMapper = new TransmissionEntityMapper();

    // The entity has no equals, so the comparison walks its fields.
    @Test
    @DisplayName("WHEN calling toEntity, THEN every domain field reaches the row, the address as typed")
    void toEntity1() {
        TransmissionRecord transmissionRecord = new TransmissionRecordBuilder()
                .id(ID)
                .createdAt(CREATED_AT)
                .status(TransmissionStatus.SENT)
                .replyTo("Visitor@Example.test")
                .subject("A question")
                .build();

        TransmissionEntity result = transmissionEntityMapper.toEntity(transmissionRecord);

        assertThat(result).usingRecursiveComparison().isEqualTo(TransmissionEntity.builder()
                .id(ID)
                .createdAt(CREATED_AT)
                .status(TransmissionStatus.SENT)
                .replyTo("Visitor@Example.test")
                .subject("A question")
                .build());
    }
}

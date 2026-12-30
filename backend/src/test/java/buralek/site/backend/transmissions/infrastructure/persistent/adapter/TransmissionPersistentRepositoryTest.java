package buralek.site.backend.transmissions.infrastructure.persistent.adapter;

import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.domain.model.TransmissionRecordBuilder;
import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import buralek.site.backend.transmissions.infrastructure.persistent.entity.TransmissionEntity;
import buralek.site.backend.transmissions.infrastructure.persistent.mapper.TransmissionEntityMapper;
import buralek.site.backend.transmissions.infrastructure.persistent.repository.TransmissionJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which query the adapter calls.
// Whether Postgres filters, sorts and ignores case as expected needs a real
// database, which a unit test does not start.
@ExtendWith(MockitoExtension.class)
class TransmissionPersistentRepositoryTest {

    private static final String SENDER = "visitor@example.test";
    private static final Instant SINCE = Instant.parse("2026-12-30T11:00:00Z");
    private static final List<Instant> ARRIVALS = List.of(
            Instant.parse("2026-12-30T11:10:00Z"),
            Instant.parse("2026-12-30T11:20:00Z"));

    @Mock
    private TransmissionJpaRepository transmissionJpaRepository;

    @Mock
    private TransmissionEntityMapper transmissionEntityMapper;

    @InjectMocks
    private TransmissionPersistentRepository transmissionPersistentRepository;

    @Test
    @DisplayName("WHEN calling findArrivalTimesAfter, THEN the whole site's times come back in the query's order")
    void findArrivalTimesAfter1() {
        when(transmissionJpaRepository.findCreatedAtAfter(SINCE)).thenReturn(ARRIVALS);

        List<Instant> result = transmissionPersistentRepository.findArrivalTimesAfter(SINCE);

        assertThat(result).containsExactlyElementsOf(ARRIVALS);
    }

    @Test
    @DisplayName("WHEN calling findSenderArrivalTimesAfter, THEN only that sender's times are queried")
    void findSenderArrivalTimesAfter1() {
        when(transmissionJpaRepository.findSenderCreatedAtAfter(SENDER, SINCE)).thenReturn(ARRIVALS);

        List<Instant> result = transmissionPersistentRepository.findSenderArrivalTimesAfter(SENDER, SINCE);

        assertThat(result).containsExactlyElementsOf(ARRIVALS);
    }

    @Test
    @DisplayName("WHEN calling countSenderTotalWithoutFailed, THEN the query leaves out the FAILED rows")
    void countSenderTotalWithoutFailed1() {
        when(transmissionJpaRepository.countSenderWithoutStatus(SENDER, TransmissionStatus.FAILED)).thenReturn(7L);

        long result = transmissionPersistentRepository.countSenderTotalWithoutFailed(SENDER);

        assertThat(result).isEqualTo(7);
    }

    @Test
    @DisplayName("WHEN calling save, THEN the mapped row is saved")
    void save1() {
        TransmissionRecord transmissionRecord = new TransmissionRecordBuilder()
                .id(UUID.randomUUID())
                .createdAt(SINCE)
                .status(TransmissionStatus.PENDING)
                .replyTo(SENDER)
                .subject("A question")
                .build();
        TransmissionEntity entity = TransmissionEntity.builder().id(transmissionRecord.id()).build();
        when(transmissionEntityMapper.toEntity(transmissionRecord)).thenReturn(entity);

        transmissionPersistentRepository.save(transmissionRecord);

        verify(transmissionJpaRepository).save(entity);
    }
}

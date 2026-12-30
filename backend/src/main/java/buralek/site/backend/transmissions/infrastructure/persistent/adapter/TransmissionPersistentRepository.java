package buralek.site.backend.transmissions.infrastructure.persistent.adapter;

import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import buralek.site.backend.transmissions.domain.port.TransmissionRepository;
import buralek.site.backend.transmissions.infrastructure.persistent.mapper.TransmissionEntityMapper;
import buralek.site.backend.transmissions.infrastructure.persistent.repository.TransmissionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Implements the domain's {@link TransmissionRepository} port with Postgres.
 *
 * <p>Each save commits on its own, so a record survives a delivery that fails
 * after it.
 */
@Component
@RequiredArgsConstructor
public class TransmissionPersistentRepository implements TransmissionRepository {

    private final TransmissionJpaRepository transmissionJpaRepository;
    private final TransmissionEntityMapper transmissionEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Instant> findArrivalTimesAfter(Instant since) {
        return transmissionJpaRepository.findCreatedAtAfter(since);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Instant> findSenderArrivalTimesAfter(String replyTo, Instant since) {
        return transmissionJpaRepository.findSenderCreatedAtAfter(replyTo, since);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSenderTotalWithoutFailed(String replyTo) {
        return transmissionJpaRepository.countSenderWithoutStatus(replyTo, TransmissionStatus.FAILED);
    }

    @Override
    @Transactional
    public void save(TransmissionRecord transmissionRecord) {
        transmissionJpaRepository.save(transmissionEntityMapper.toEntity(transmissionRecord));
    }
}

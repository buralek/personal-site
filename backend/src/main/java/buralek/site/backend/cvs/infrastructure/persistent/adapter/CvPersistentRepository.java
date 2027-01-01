package buralek.site.backend.cvs.infrastructure.persistent.adapter;

import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.port.CvRepository;
import buralek.site.backend.cvs.infrastructure.persistent.entity.CvEntity;
import buralek.site.backend.cvs.infrastructure.persistent.mapper.CvEntityMapper;
import buralek.site.backend.cvs.infrastructure.persistent.repository.CvJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implements the domain's {@link CvRepository} port with Postgres.
 */
@Component
@RequiredArgsConstructor
public class CvPersistentRepository implements CvRepository {

    private final CvJpaRepository cvJpaRepository;
    private final CvEntityMapper cvEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Cv> find() {
        return cvJpaRepository.findById(CvEntity.CV_ID).map(cvEntityMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists() {
        return cvJpaRepository.existsById(CvEntity.CV_ID);
    }

    /** Writes the one row, whether or not it exists. */
    @Override
    @Transactional
    public Cv save(Cv cv) {
        CvEntity saved = cvJpaRepository.save(cvEntityMapper.toEntity(cv));
        return cvEntityMapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void delete() {
        cvJpaRepository.deleteById(CvEntity.CV_ID);
    }
}

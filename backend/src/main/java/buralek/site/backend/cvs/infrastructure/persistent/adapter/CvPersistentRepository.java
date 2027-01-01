package buralek.site.backend.cvs.infrastructure.persistent.adapter;

import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.port.CvRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implements the domain's {@link CvRepository} port. It stores nothing yet:
 * no CV ever exists, and a saved one is dropped.
 */
@Component
public class CvPersistentRepository implements CvRepository {

    @Override
    public Optional<Cv> find() {
        return Optional.empty();
    }

    @Override
    public boolean exists() {
        return false;
    }

    @Override
    public Cv save(Cv cv) {
        return cv;
    }

    @Override
    public void delete() {
        // Nothing is stored, so nothing needs removing.
    }
}

package buralek.site.backend.cvs.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.model.SavedCv;
import buralek.site.backend.cvs.domain.model.SavedCvBuilder;
import buralek.site.backend.cvs.domain.port.CvRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Serves and stores the owner's CV.
 *
 * <p>Only a read fails when no CV is stored, with
 * {@link ResourceNotFoundException}. Storing creates the CV. Deleting does
 * nothing, because the CV is already gone.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CvService {

    private static final String RESOURCE_TYPE = "cv";

    // The exception asks for an id, and the one CV has none of its own.
    private static final String RESOURCE_ID = "current";

    private final CvRepository cvRepository;

    public Cv getCv() {
        return cvRepository.find()
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_TYPE, RESOURCE_ID));
    }

    /**
     * Stores the CV, creating or replacing it.
     *
     * <p>The existence check and the save are two calls, so two concurrent
     * first uploads could both report {@code created}. The station has one
     * writer, so the race cannot happen in practice.
     */
    public SavedCv putCv(Cv cv) {
        boolean created = !cvRepository.exists();
        Cv saved = cvRepository.save(cv);
        log.info("{} the CV, [{}] bytes", created ? "Created" : "Replaced", saved.content().length);
        return new SavedCvBuilder()
                .cv(saved)
                .created(created)
                .build();
    }

    /**
     * Makes sure no CV is stored. A missing CV is not an error: the outcome
     * the caller asked for already holds.
     */
    public void deleteCv() {
        cvRepository.delete();
        log.info("Deleted the CV, if it existed");
    }
}

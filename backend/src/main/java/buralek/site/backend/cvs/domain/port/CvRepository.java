package buralek.site.backend.cvs.domain.port;

import buralek.site.backend.cvs.domain.model.Cv;

import java.util.Optional;

/**
 * Where the domain reads and writes the station's one CV. Infrastructure
 * implements it.
 */
public interface CvRepository {

    /** The stored CV, or empty when the owner has not uploaded one. */
    Optional<Cv> find();

    /** Whether a CV is stored. Does not load the file. */
    boolean exists();

    /**
     * Stores the CV. It replaces the existing one, if any.
     *
     * @return the CV as stored
     */
    Cv save(Cv cv);

    /** Removes the CV. Does nothing when none is stored. */
    void delete();
}

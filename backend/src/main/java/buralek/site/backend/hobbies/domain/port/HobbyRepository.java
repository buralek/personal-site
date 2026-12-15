package buralek.site.backend.hobbies.domain.port;

import buralek.site.backend.hobbies.domain.model.Hobby;

import java.util.List;
import java.util.Optional;

/**
 * Where the domain reads and writes hobbies. Infrastructure implements it.
 */
public interface HobbyRepository {

    /**
     * Every hobby, in the order readers see them: by sort order, then by id.
     *
     * <p>The order is part of the result: clients number hobbies by it.
     */
    List<Hobby> findAll();

    Optional<Hobby> findById(String id);

    boolean existsById(String id);

    /**
     * Stores the hobby under its id. It inserts a new hobby or replaces
     * every field of an existing one.
     *
     * @return the hobby as stored
     */
    Hobby save(Hobby hobby);

    /** Removes the hobby with the id. Does nothing when no hobby has it. */
    void deleteById(String id);
}

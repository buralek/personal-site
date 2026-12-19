package buralek.site.backend.hobbies.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.SavedHobby;
import buralek.site.backend.hobbies.domain.model.SavedHobbyBuilder;
import buralek.site.backend.hobbies.domain.port.HobbyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serves and stores the owner's hobbies.
 *
 * <p>Only a read fails on an unknown id, with {@link ResourceNotFoundException}.
 * Storing creates the hobby. Deleting does nothing, because the hobby is
 * already gone.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HobbyService {

    private final HobbyRepository hobbyRepository;

    public List<Hobby> getHobbies() {
        List<Hobby> hobbies = hobbyRepository.findAll();
        log.debug("Found [{}] hobbies", hobbies.size());
        return hobbies;
    }

    public Hobby getHobby(String id) {
        return hobbyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("hobby", id));
    }

    /**
     * Stores the hobby under its id, creating or replacing it.
     *
     * <p>The existence check and the save are two calls, so two concurrent
     * writes to a new id could both report {@code created}. The station has
     * one writer, so the race cannot happen in practice.
     */
    public SavedHobby putHobby(Hobby hobby) {
        boolean created = !hobbyRepository.existsById(hobby.id());
        Hobby saved = hobbyRepository.save(hobby);
        log.info("{} hobby [{}]", created ? "Created" : "Replaced", saved.id());
        return new SavedHobbyBuilder()
                .hobby(saved)
                .created(created)
                .build();
    }

    /**
     * Makes sure no hobby has the id. An unknown id is not an error: the
     * outcome the caller asked for already holds.
     */
    public void deleteHobby(String id) {
        hobbyRepository.deleteById(id);
        log.info("Deleted hobby [{}], if it existed", id);
    }
}

package buralek.site.backend.hobbies.application.mapper;

import buralek.site.backend.hobbies.application.dto.HobbiesResponse;
import buralek.site.backend.hobbies.application.dto.HobbiesResponseBuilder;
import buralek.site.backend.hobbies.application.dto.HobbyRequest;
import buralek.site.backend.hobbies.application.dto.HobbyResponse;
import buralek.site.backend.hobbies.application.dto.HobbyResponseBuilder;
import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Maps hobbies between the wire and the domain model, in both directions.
 */
@Service
public class HobbyMapper {

    /** Keeps the list order: clients number hobbies by their position. */
    public HobbiesResponse toHobbiesResponse(List<Hobby> hobbies) {
        return new HobbiesResponseBuilder()
                .hobbies(hobbies.stream().map(this::toHobbyResponse).toList())
                .build();
    }

    public HobbyResponse toHobbyResponse(Hobby hobby) {
        return new HobbyResponseBuilder()
                .id(hobby.id())
                .sortOrder(hobby.sortOrder())
                .name(hobby.name())
                .fullName(hobby.fullName())
                .myth(hobby.myth())
                .rightAscension(hobby.rightAscension())
                .magnitude(hobby.magnitude())
                .build();
    }

    /**
     * Builds the domain hobby from the path id and a validated request. The
     * request has no id of its own.
     */
    public Hobby toHobby(String id, HobbyRequest request) {
        return new HobbyBuilder()
                .id(id)
                .sortOrder(request.sortOrder())
                .name(request.name())
                .fullName(request.fullName())
                .myth(request.myth())
                .rightAscension(request.rightAscension())
                .magnitude(request.magnitude())
                .build();
    }
}

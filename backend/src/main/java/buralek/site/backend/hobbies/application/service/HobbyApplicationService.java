package buralek.site.backend.hobbies.application.service;

import buralek.site.backend.hobbies.application.dto.HobbiesResponse;
import buralek.site.backend.hobbies.application.dto.HobbyRequest;
import buralek.site.backend.hobbies.application.dto.HobbyResponse;
import buralek.site.backend.hobbies.application.dto.SavedHobbyResult;
import buralek.site.backend.hobbies.application.dto.SavedHobbyResultBuilder;
import buralek.site.backend.hobbies.application.mapper.HobbyMapper;
import buralek.site.backend.hobbies.domain.model.SavedHobby;
import buralek.site.backend.hobbies.domain.service.HobbyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The hobbies use cases: translates between the wire and the domain.
 */
@Service
@RequiredArgsConstructor
public class HobbyApplicationService {

    private final HobbyService hobbyService;
    private final HobbyMapper hobbyMapper;

    public HobbiesResponse getHobbies() {
        return hobbyMapper.toHobbiesResponse(hobbyService.getHobbies());
    }

    public HobbyResponse getHobby(String id) {
        return hobbyMapper.toHobbyResponse(hobbyService.getHobby(id));
    }

    public SavedHobbyResult putHobby(String id, HobbyRequest request) {
        SavedHobby saved = hobbyService.putHobby(hobbyMapper.toHobby(id, request));
        return new SavedHobbyResultBuilder()
                .hobby(hobbyMapper.toHobbyResponse(saved.hobby()))
                .created(saved.created())
                .build();
    }

    public void deleteHobby(String id) {
        hobbyService.deleteHobby(id);
    }
}

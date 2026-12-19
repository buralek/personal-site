package buralek.site.backend.hobbies.application.service;

import buralek.site.backend.hobbies.application.dto.HobbiesResponse;
import buralek.site.backend.hobbies.application.dto.HobbiesResponseBuilder;
import buralek.site.backend.hobbies.application.dto.HobbyRequest;
import buralek.site.backend.hobbies.application.dto.HobbyRequestBuilder;
import buralek.site.backend.hobbies.application.dto.HobbyResponse;
import buralek.site.backend.hobbies.application.dto.HobbyResponseBuilder;
import buralek.site.backend.hobbies.application.dto.SavedHobbyResult;
import buralek.site.backend.hobbies.application.mapper.HobbyMapper;
import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import buralek.site.backend.hobbies.domain.model.SavedHobbyBuilder;
import buralek.site.backend.hobbies.domain.service.HobbyService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HobbyApplicationServiceTest {

    @Mock
    private HobbyService hobbyService;

    @Mock
    private HobbyMapper hobbyMapper;

    @InjectMocks
    private HobbyApplicationService hobbyApplicationService;

    @Test
    @DisplayName("WHEN calling getHobbies, THEN the domain hobbies are mapped and the response is returned")
    void getHobbies1() {
        List<Hobby> hobbies = List.of(buildHobby());
        HobbiesResponse response = new HobbiesResponseBuilder().hobbies(List.of()).build();
        when(hobbyService.getHobbies()).thenReturn(hobbies);
        when(hobbyMapper.toHobbiesResponse(hobbies)).thenReturn(response);

        HobbiesResponse result = hobbyApplicationService.getHobbies();

        assertThat(result).isSameAs(response);
        verify(hobbyMapper).toHobbiesResponse(hobbies);
    }

    @Test
    @DisplayName("WHEN calling getHobby, THEN the domain hobby is mapped and the response is returned")
    void getHobby1() {
        Hobby hobby = buildHobby();
        HobbyResponse response = buildHobbyResponse();
        when(hobbyService.getHobby("cycling")).thenReturn(hobby);
        when(hobbyMapper.toHobbyResponse(hobby)).thenReturn(response);

        HobbyResponse result = hobbyApplicationService.getHobby("cycling");

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling putHobby, THEN the path id and request reach the domain and the created flag comes back")
    void putHobby1() {
        HobbyRequest request = buildHobbyRequest();
        Hobby hobby = buildHobby();
        HobbyResponse response = buildHobbyResponse();
        when(hobbyMapper.toHobby("cycling", request)).thenReturn(hobby);
        when(hobbyService.putHobby(hobby))
                .thenReturn(new SavedHobbyBuilder().hobby(hobby).created(true).build());
        when(hobbyMapper.toHobbyResponse(hobby)).thenReturn(response);

        SavedHobbyResult result = hobbyApplicationService.putHobby("cycling", request);

        assertThat(result.hobby()).isSameAs(response);
        assertThat(result.created()).isTrue();
    }

    @Test
    @DisplayName("WHEN putHobby replaces a hobby, THEN the result says it was not created")
    void putHobby2() {
        HobbyRequest request = buildHobbyRequest();
        Hobby hobby = buildHobby();
        when(hobbyMapper.toHobby("cycling", request)).thenReturn(hobby);
        when(hobbyService.putHobby(hobby))
                .thenReturn(new SavedHobbyBuilder().hobby(hobby).created(false).build());
        when(hobbyMapper.toHobbyResponse(hobby)).thenReturn(buildHobbyResponse());

        SavedHobbyResult result = hobbyApplicationService.putHobby("cycling", request);

        assertThat(result.created()).isFalse();
    }

    @Test
    @DisplayName("WHEN calling deleteHobby, THEN the domain deletes the id")
    void deleteHobby1() {
        hobbyApplicationService.deleteHobby("cycling");

        verify(hobbyService).deleteHobby("cycling");
    }

    private static Hobby buildHobby() {
        return new HobbyBuilder()
                .id("cycling")
                .sortOrder(2)
                .name("CYCLING")
                .fullName("Bike")
                .myth("cycling-myth")
                .rightAscension("05h 12m")
                .magnitude(1.8)
                .build();
    }

    private static HobbyRequest buildHobbyRequest() {
        return new HobbyRequestBuilder()
                .name("CYCLING")
                .fullName("Bike")
                .myth("cycling-myth")
                .rightAscension("05h 12m")
                .magnitude(1.8)
                .sortOrder(2)
                .build();
    }

    private static HobbyResponse buildHobbyResponse() {
        return new HobbyResponseBuilder()
                .id("cycling")
                .sortOrder(2)
                .name("CYCLING")
                .fullName("Bike")
                .myth("cycling-myth")
                .rightAscension("05h 12m")
                .magnitude(1.8)
                .build();
    }
}

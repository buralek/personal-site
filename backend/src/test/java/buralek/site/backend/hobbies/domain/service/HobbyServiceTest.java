package buralek.site.backend.hobbies.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import buralek.site.backend.hobbies.domain.model.SavedHobby;
import buralek.site.backend.hobbies.domain.port.HobbyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HobbyServiceTest {

    @Mock
    private HobbyRepository hobbyRepository;

    @InjectMocks
    private HobbyService hobbyService;

    @Test
    @DisplayName("WHEN calling getHobbies, THEN every hobby from the port is returned in the port's order")
    void getHobbies1() {
        List<Hobby> hobbies = List.of(
                buildHobby("reading", 2, 1.5),
                buildHobby("plants", 1, 3.0));
        when(hobbyRepository.findAll()).thenReturn(hobbies);

        List<Hobby> result = hobbyService.getHobbies();

        assertThat(result).containsExactlyElementsOf(hobbies);
    }

    @Test
    @DisplayName("WHEN the port holds no hobbies, THEN an empty list is returned")
    void getHobbies2() {
        when(hobbyRepository.findAll()).thenReturn(List.of());

        List<Hobby> result = hobbyService.getHobbies();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling getHobby with a known id, THEN that hobby is returned")
    void getHobby1() {
        Hobby hobby = buildHobby("reading", 1, 1.5);
        when(hobbyRepository.findById("reading")).thenReturn(Optional.of(hobby));

        Hobby result = hobbyService.getHobby("reading");

        assertThat(result).isEqualTo(hobby);
    }

    @Test
    @DisplayName("WHEN calling getHobby with an unknown id, THEN ResourceNotFoundException names the hobby and the id")
    void getHobby2() {
        when(hobbyRepository.findById("missing")).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> hobbyService.getHobby("missing"));

        assertThat(exception.getResourceType()).isEqualTo("hobby");
        assertThat(exception.getResourceId()).isEqualTo("missing");
    }

    @Test
    @DisplayName("WHEN calling putHobby with a new id, THEN the hobby is saved and reported as created")
    void putHobby1() {
        Hobby hobby = buildHobby("chess", 0, 3.0);
        when(hobbyRepository.existsById("chess")).thenReturn(false);
        when(hobbyRepository.save(hobby)).thenReturn(hobby);

        SavedHobby result = hobbyService.putHobby(hobby);

        assertThat(result.hobby()).isEqualTo(hobby);
        assertThat(result.created()).isTrue();
        verify(hobbyRepository).save(hobby);
    }

    @Test
    @DisplayName("WHEN calling putHobby with an existing id, THEN the hobby is saved and reported as replaced")
    void putHobby2() {
        Hobby hobby = buildHobby("reading", 1, 1.5);
        when(hobbyRepository.existsById("reading")).thenReturn(true);
        when(hobbyRepository.save(hobby)).thenReturn(hobby);

        SavedHobby result = hobbyService.putHobby(hobby);

        assertThat(result.created()).isFalse();
        verify(hobbyRepository).save(hobby);
    }

    @Test
    @DisplayName("WHEN the port returns a stored hobby that differs from the input, THEN the stored one is returned")
    void putHobby3() {
        Hobby hobby = buildHobby("reading", 1, 1.5);
        Hobby stored = buildHobby("reading", 4, -0.5);
        when(hobbyRepository.existsById("reading")).thenReturn(true);
        when(hobbyRepository.save(hobby)).thenReturn(stored);

        SavedHobby result = hobbyService.putHobby(hobby);

        assertThat(result.hobby()).isEqualTo(stored);
    }

    @Test
    @DisplayName("WHEN calling deleteHobby with a known id, THEN the port deletes it")
    void deleteHobby1() {
        hobbyService.deleteHobby("reading");

        verify(hobbyRepository).deleteById("reading");
    }

    @Test
    @DisplayName("WHEN calling deleteHobby with an unknown id, THEN no exception and no existence check, only the delete")
    void deleteHobby2() {
        hobbyService.deleteHobby("missing");

        verify(hobbyRepository).deleteById("missing");
        verifyNoMoreInteractions(hobbyRepository);
    }

    private static Hobby buildHobby(String id, int sortOrder, double magnitude) {
        return new HobbyBuilder()
                .id(id)
                .sortOrder(sortOrder)
                .name(id.toUpperCase())
                .fullName(id + "-constellation")
                .myth(id + "-myth")
                .rightAscension("02h 15m")
                .magnitude(magnitude)
                .build();
    }
}

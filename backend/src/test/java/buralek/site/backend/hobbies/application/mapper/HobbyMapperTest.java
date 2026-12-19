package buralek.site.backend.hobbies.application.mapper;

import buralek.site.backend.hobbies.application.dto.HobbiesResponse;
import buralek.site.backend.hobbies.application.dto.HobbyRequestBuilder;
import buralek.site.backend.hobbies.application.dto.HobbyResponse;
import buralek.site.backend.hobbies.application.dto.HobbyResponseBuilder;
import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HobbyMapperTest {

    private final HobbyMapper hobbyMapper = new HobbyMapper();

    @Test
    @DisplayName("WHEN calling toHobbyResponse, THEN every field is copied")
    void toHobbyResponse1() {
        Hobby hobby = buildHobby("cycling", 2);

        HobbyResponse result = hobbyMapper.toHobbyResponse(hobby);

        assertThat(result).isEqualTo(new HobbyResponseBuilder()
                .id("cycling")
                .sortOrder(2)
                .name("CYCLING-NAME")
                .fullName("cycling-full-name")
                .myth("cycling-myth")
                .rightAscension("05h 12m")
                .magnitude(1.8)
                .build());
    }

    @Test
    @DisplayName("WHEN calling toHobbiesResponse with several hobbies, THEN the list order is kept")
    void toHobbiesResponse1() {
        List<Hobby> hobbies = List.of(
                buildHobby("reading", 3),
                buildHobby("board-games", 1),
                buildHobby("cycling", 2));

        HobbiesResponse result = hobbyMapper.toHobbiesResponse(hobbies);

        assertThat(result.hobbies())
                .extracting(HobbyResponse::id)
                .containsExactly("reading", "board-games", "cycling");
    }

    @Test
    @DisplayName("WHEN calling toHobbiesResponse with no hobbies, THEN the response holds an empty list")
    void toHobbiesResponse2() {
        HobbiesResponse result = hobbyMapper.toHobbiesResponse(List.of());

        assertThat(result.hobbies()).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling toHobby, THEN the path id and every request field reach the domain model")
    void toHobby1() {
        Hobby result = hobbyMapper.toHobby("chess", new HobbyRequestBuilder()
                .name("CHESS")
                .fullName("Knight")
                .myth("A test hobby.")
                .rightAscension("02h 15m")
                .magnitude(-1.5)
                .sortOrder(0)
                .build());

        assertThat(result).isEqualTo(new HobbyBuilder()
                .id("chess")
                .sortOrder(0)
                .name("CHESS")
                .fullName("Knight")
                .myth("A test hobby.")
                .rightAscension("02h 15m")
                .magnitude(-1.5)
                .build());
    }

    private static Hobby buildHobby(String id, int sortOrder) {
        return new HobbyBuilder()
                .id(id)
                .sortOrder(sortOrder)
                .name(id.toUpperCase() + "-NAME")
                .fullName(id + "-full-name")
                .myth(id + "-myth")
                .rightAscension("05h 12m")
                .magnitude(1.8)
                .build();
    }
}

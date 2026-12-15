package buralek.site.backend.hobbies.infrastructure.persistent.mapper;

import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import buralek.site.backend.hobbies.infrastructure.persistent.entity.HobbyEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HobbyEntityMapperTest {

    private final HobbyEntityMapper hobbyEntityMapper = new HobbyEntityMapper();

    @Test
    @DisplayName("WHEN calling toDomain with a full row, THEN every column reaches the domain model")
    void toDomain1() {
        HobbyEntity entity = HobbyEntity.builder()
                .id("reading")
                .sortOrder(3)
                .name("READING")
                .fullName("The Open Book")
                .myth("A book left open on the sky.")
                .rightAscension("03h 47m")
                .magnitude(1.5)
                .build();

        Hobby result = hobbyEntityMapper.toDomain(entity);

        assertThat(result).isEqualTo(new HobbyBuilder()
                .id("reading")
                .sortOrder(3)
                .name("READING")
                .fullName("The Open Book")
                .myth("A book left open on the sky.")
                .rightAscension("03h 47m")
                .magnitude(1.5)
                .build());
    }

    @Test
    @DisplayName("WHEN calling toDomain with a negative magnitude and sort order 0, THEN both survive unchanged")
    void toDomain2() {
        HobbyEntity entity = HobbyEntity.builder()
                .id("chess")
                .sortOrder(0)
                .name("CHESS")
                .fullName("Knight")
                .myth("A test hobby.")
                .rightAscension("02h 15m")
                .magnitude(-0.5)
                .build();

        Hobby result = hobbyEntityMapper.toDomain(entity);

        assertThat(result.sortOrder()).isZero();
        assertThat(result.magnitude()).isEqualTo(-0.5);
    }

    // The entity has no equals, so the comparison walks its fields.
    @Test
    @DisplayName("WHEN calling toEntity, THEN every domain field, sort_order included, reaches the row")
    void toEntity1() {
        Hobby hobby = new HobbyBuilder()
                .id("reading")
                .sortOrder(3)
                .name("READING")
                .fullName("The Open Book")
                .myth("A book left open on the sky.")
                .rightAscension("03h 47m")
                .magnitude(1.5)
                .build();

        HobbyEntity result = hobbyEntityMapper.toEntity(hobby);

        assertThat(result).usingRecursiveComparison().isEqualTo(HobbyEntity.builder()
                .id("reading")
                .sortOrder(3)
                .name("READING")
                .fullName("The Open Book")
                .myth("A book left open on the sky.")
                .rightAscension("03h 47m")
                .magnitude(1.5)
                .build());
    }
}

package buralek.site.backend.hobbies.infrastructure.persistent.adapter;

import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import buralek.site.backend.hobbies.infrastructure.persistent.entity.HobbyEntity;
import buralek.site.backend.hobbies.infrastructure.persistent.mapper.HobbyEntityMapper;
import buralek.site.backend.hobbies.infrastructure.persistent.repository.HobbyJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which Spring Data method the
// adapter calls and that it maps each row. Whether Postgres sorts or saves as
// expected needs a real database, which a unit test does not start.
@ExtendWith(MockitoExtension.class)
class HobbyPersistentRepositoryTest {

    @Mock
    private HobbyJpaRepository hobbyJpaRepository;

    @Mock
    private HobbyEntityMapper hobbyEntityMapper;

    @InjectMocks
    private HobbyPersistentRepository hobbyPersistentRepository;

    @Test
    @DisplayName("WHEN calling findAll, THEN the query ordered by sort_order and id runs and each row is mapped in the order returned")
    void findAll1() {
        HobbyEntity first = buildEntity("plants", 1);
        HobbyEntity second = buildEntity("reading", 2);
        Hobby firstHobby = buildHobby("plants", 1);
        Hobby secondHobby = buildHobby("reading", 2);
        when(hobbyJpaRepository.findAllByOrderBySortOrderAscIdAsc()).thenReturn(List.of(first, second));
        when(hobbyEntityMapper.toDomain(first)).thenReturn(firstHobby);
        when(hobbyEntityMapper.toDomain(second)).thenReturn(secondHobby);

        List<Hobby> result = hobbyPersistentRepository.findAll();

        assertThat(result).containsExactly(firstHobby, secondHobby);
        verify(hobbyJpaRepository).findAllByOrderBySortOrderAscIdAsc();
    }

    @Test
    @DisplayName("WHEN the table holds no rows, THEN an empty list is returned")
    void findAll2() {
        when(hobbyJpaRepository.findAllByOrderBySortOrderAscIdAsc()).thenReturn(List.of());

        List<Hobby> result = hobbyPersistentRepository.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling findById with a known id, THEN the row is mapped to the domain")
    void findById1() {
        HobbyEntity entity = buildEntity("reading", 1);
        Hobby hobby = buildHobby("reading", 1);
        when(hobbyJpaRepository.findById("reading")).thenReturn(Optional.of(entity));
        when(hobbyEntityMapper.toDomain(entity)).thenReturn(hobby);

        Optional<Hobby> result = hobbyPersistentRepository.findById("reading");

        assertThat(result).contains(hobby);
    }

    @Test
    @DisplayName("WHEN calling findById with an unknown id, THEN an empty Optional is returned")
    void findById2() {
        when(hobbyJpaRepository.findById("missing")).thenReturn(Optional.empty());

        Optional<Hobby> result = hobbyPersistentRepository.findById("missing");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling existsById, THEN Spring Data's answer is returned")
    void existsById1() {
        when(hobbyJpaRepository.existsById("reading")).thenReturn(true);

        boolean result = hobbyPersistentRepository.existsById("reading");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("WHEN calling save, THEN the hobby is mapped to a row, saved, and the stored row is mapped back")
    void save1() {
        Hobby hobby = buildHobby("reading", 1);
        HobbyEntity entity = buildEntity("reading", 1);
        HobbyEntity stored = buildEntity("reading", 1);
        Hobby storedHobby = buildHobby("reading", 1);
        when(hobbyEntityMapper.toEntity(hobby)).thenReturn(entity);
        when(hobbyJpaRepository.save(entity)).thenReturn(stored);
        when(hobbyEntityMapper.toDomain(stored)).thenReturn(storedHobby);

        Hobby result = hobbyPersistentRepository.save(hobby);

        assertThat(result).isSameAs(storedHobby);
        verify(hobbyJpaRepository).save(entity);
    }

    @Test
    @DisplayName("WHEN calling deleteById, THEN Spring Data deletes the id")
    void deleteById1() {
        hobbyPersistentRepository.deleteById("reading");

        verify(hobbyJpaRepository).deleteById("reading");
    }

    private static HobbyEntity buildEntity(String id, int sortOrder) {
        return HobbyEntity.builder()
                .id(id)
                .sortOrder(sortOrder)
                .name(id.toUpperCase())
                .fullName(id + "-full-name")
                .myth(id + "-myth")
                .rightAscension("02h 15m")
                .magnitude(2.0)
                .build();
    }

    private static Hobby buildHobby(String id, int sortOrder) {
        return new HobbyBuilder()
                .id(id)
                .sortOrder(sortOrder)
                .name(id.toUpperCase())
                .fullName(id + "-full-name")
                .myth(id + "-myth")
                .rightAscension("02h 15m")
                .magnitude(2.0)
                .build();
    }
}

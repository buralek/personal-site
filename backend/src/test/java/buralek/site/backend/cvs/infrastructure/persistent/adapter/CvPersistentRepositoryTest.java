package buralek.site.backend.cvs.infrastructure.persistent.adapter;

import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.model.CvBuilder;
import buralek.site.backend.cvs.infrastructure.persistent.entity.CvEntity;
import buralek.site.backend.cvs.infrastructure.persistent.mapper.CvEntityMapper;
import buralek.site.backend.cvs.infrastructure.persistent.repository.CvJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which Spring Data method the
// adapter calls and that it maps the row. Whether Postgres stores the file as
// expected needs a real database, which a unit test does not start.
@ExtendWith(MockitoExtension.class)
class CvPersistentRepositoryTest {

    @Mock
    private CvJpaRepository cvJpaRepository;

    @Mock
    private CvEntityMapper cvEntityMapper;

    @InjectMocks
    private CvPersistentRepository cvPersistentRepository;

    @Test
    @DisplayName("WHEN the row exists, THEN find returns it mapped")
    void find1() {
        CvEntity entity = buildEntity("stored");
        Cv cv = buildCv("stored");
        when(cvJpaRepository.findById(CvEntity.CV_ID)).thenReturn(Optional.of(entity));
        when(cvEntityMapper.toDomain(entity)).thenReturn(cv);

        Optional<Cv> result = cvPersistentRepository.find();

        assertThat(result).containsSame(cv);
    }

    @Test
    @DisplayName("WHEN the table is empty, THEN find returns empty")
    void find2() {
        when(cvJpaRepository.findById(CvEntity.CV_ID)).thenReturn(Optional.empty());

        Optional<Cv> result = cvPersistentRepository.find();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN the row exists, THEN exists returns true")
    void exists1() {
        when(cvJpaRepository.existsById(CvEntity.CV_ID)).thenReturn(true);

        assertThat(cvPersistentRepository.exists()).isTrue();
    }

    @Test
    @DisplayName("WHEN the table is empty, THEN exists returns false")
    void exists2() {
        when(cvJpaRepository.existsById(CvEntity.CV_ID)).thenReturn(false);

        assertThat(cvPersistentRepository.exists()).isFalse();
    }

    @Test
    @DisplayName("WHEN calling save, THEN the mapped row is saved and the stored row is returned mapped")
    void save1() {
        Cv cv = buildCv("input");
        CvEntity entity = buildEntity("input");
        CvEntity savedEntity = buildEntity("stored");
        Cv stored = buildCv("stored");
        when(cvEntityMapper.toEntity(cv)).thenReturn(entity);
        when(cvJpaRepository.save(entity)).thenReturn(savedEntity);
        when(cvEntityMapper.toDomain(savedEntity)).thenReturn(stored);

        Cv result = cvPersistentRepository.save(cv);

        assertThat(result).isSameAs(stored);
    }

    @Test
    @DisplayName("WHEN calling delete, THEN the one row is deleted by its id")
    void delete1() {
        cvPersistentRepository.delete();

        verify(cvJpaRepository).deleteById(CvEntity.CV_ID);
    }

    private static CvEntity buildEntity(String text) {
        return CvEntity.builder()
                .id(CvEntity.CV_ID)
                .content(toPdf(text))
                .build();
    }

    private static Cv buildCv(String text) {
        return new CvBuilder().content(toPdf(text)).build();
    }

    private static byte[] toPdf(String text) {
        return ("%PDF-" + text).getBytes(StandardCharsets.US_ASCII);
    }
}

package buralek.site.backend.cvs.infrastructure.persistent.mapper;

import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.model.CvBuilder;
import buralek.site.backend.cvs.infrastructure.persistent.entity.CvEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CvEntityMapperTest {

    // 0x00 and 0xFF never survive a text conversion, so they prove the bytes
    // are copied as they are.
    private static final byte[] CONTENT = {'%', 'P', 'D', 'F', '-', 0x00, (byte) 0xFF};

    private final CvEntityMapper cvEntityMapper = new CvEntityMapper();

    @Test
    @DisplayName("WHEN calling toDomain, THEN the file reaches the domain model byte for byte")
    void toDomain1() {
        CvEntity entity = CvEntity.builder()
                .id(CvEntity.CV_ID)
                .content(CONTENT)
                .build();

        Cv result = cvEntityMapper.toDomain(entity);

        assertThat(result.content()).containsExactly(CONTENT);
    }

    @Test
    @DisplayName("WHEN calling toEntity, THEN the row has the one allowed id and the file byte for byte")
    void toEntity1() {
        Cv cv = new CvBuilder().content(CONTENT).build();

        CvEntity result = cvEntityMapper.toEntity(cv);

        assertThat(result.getId()).isEqualTo(CvEntity.CV_ID);
        assertThat(result.getContent()).containsExactly(CONTENT);
    }
}

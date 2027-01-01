package buralek.site.backend.cvs.infrastructure.persistent.mapper;

import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.model.CvBuilder;
import buralek.site.backend.cvs.infrastructure.persistent.entity.CvEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between the {@code cvs} row and the domain model, in both directions.
 * The domain has no id, so the mapper sets the row's fixed one.
 */
@Component
public class CvEntityMapper {

    public Cv toDomain(CvEntity entity) {
        return new CvBuilder()
                .content(entity.getContent())
                .build();
    }

    public CvEntity toEntity(Cv cv) {
        return CvEntity.builder()
                .id(CvEntity.CV_ID)
                .content(cv.content())
                .build();
    }
}

package buralek.site.backend.hobbies.infrastructure.persistent.mapper;

import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.model.HobbyBuilder;
import buralek.site.backend.hobbies.infrastructure.persistent.entity.HobbyEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between a {@code hobbies} row and the domain model, in both
 * directions. Every column has a matching domain field.
 */
@Component
public class HobbyEntityMapper {

    public Hobby toDomain(HobbyEntity entity) {
        return new HobbyBuilder()
                .id(entity.getId())
                .sortOrder(entity.getSortOrder())
                .name(entity.getName())
                .fullName(entity.getFullName())
                .myth(entity.getMyth())
                .rightAscension(entity.getRightAscension())
                .magnitude(entity.getMagnitude())
                .build();
    }

    public HobbyEntity toEntity(Hobby hobby) {
        return HobbyEntity.builder()
                .id(hobby.id())
                .sortOrder(hobby.sortOrder())
                .name(hobby.name())
                .fullName(hobby.fullName())
                .myth(hobby.myth())
                .rightAscension(hobby.rightAscension())
                .magnitude(hobby.magnitude())
                .build();
    }
}

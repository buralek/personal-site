package buralek.site.backend.hobbies.infrastructure.persistent.adapter;

import buralek.site.backend.hobbies.domain.model.Hobby;
import buralek.site.backend.hobbies.domain.port.HobbyRepository;
import buralek.site.backend.hobbies.infrastructure.persistent.entity.HobbyEntity;
import buralek.site.backend.hobbies.infrastructure.persistent.mapper.HobbyEntityMapper;
import buralek.site.backend.hobbies.infrastructure.persistent.repository.HobbyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements the domain's {@link HobbyRepository} port with Postgres.
 */
@Component
@RequiredArgsConstructor
public class HobbyPersistentRepository implements HobbyRepository {

    private final HobbyJpaRepository hobbyJpaRepository;
    private final HobbyEntityMapper hobbyEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Hobby> findAll() {
        return hobbyJpaRepository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(hobbyEntityMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Hobby> findById(String id) {
        return hobbyJpaRepository.findById(id).map(hobbyEntityMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(String id) {
        return hobbyJpaRepository.existsById(id);
    }

    @Override
    @Transactional
    public Hobby save(Hobby hobby) {
        HobbyEntity saved = hobbyJpaRepository.save(hobbyEntityMapper.toEntity(hobby));
        return hobbyEntityMapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void deleteById(String id) {
        hobbyJpaRepository.deleteById(id);
    }
}

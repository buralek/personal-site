package buralek.site.backend.projects.infrastructure.persistent.adapter;

import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.port.ProjectRepository;
import buralek.site.backend.projects.infrastructure.persistent.entity.ProjectEntity;
import buralek.site.backend.projects.infrastructure.persistent.mapper.ProjectEntityMapper;
import buralek.site.backend.projects.infrastructure.persistent.repository.ProjectJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements the domain's {@link ProjectRepository} port with Postgres.
 */
@Component
@RequiredArgsConstructor
public class ProjectPersistentRepository implements ProjectRepository {

    private final ProjectJpaRepository projectJpaRepository;
    private final ProjectEntityMapper projectEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return projectJpaRepository.findAllByOrderBySortOrderAscUrlAsc().stream()
                .map(projectEntityMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Project> findById(String url) {
        return projectJpaRepository.findById(url).map(projectEntityMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(String url) {
        return projectJpaRepository.existsById(url);
    }

    @Override
    @Transactional
    public Project save(Project project) {
        ProjectEntity saved = projectJpaRepository.save(projectEntityMapper.toEntity(project));
        return projectEntityMapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void deleteById(String url) {
        projectJpaRepository.deleteById(url);
    }
}

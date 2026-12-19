package buralek.site.backend.controlpanels.infrastructure.persistent.adapter;

import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.port.StackRepository;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.StackChannelEntity;
import buralek.site.backend.controlpanels.infrastructure.persistent.mapper.ControlPanelEntityMapper;
import buralek.site.backend.controlpanels.infrastructure.persistent.repository.StackChannelJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implements the domain's {@link StackRepository} port with Postgres.
 */
@Component
@RequiredArgsConstructor
public class StackPersistentRepository implements StackRepository {

    private final StackChannelJpaRepository stackChannelJpaRepository;
    private final ControlPanelEntityMapper controlPanelEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public Stack find() {
        return controlPanelEntityMapper.toStack(stackChannelJpaRepository.findAllByOrderBySortOrderAsc());
    }

    /**
     * Deletes every channel and inserts the new ones, in one transaction. A
     * reader therefore sees the old stack or the new one, never a mix.
     */
    @Override
    @Transactional
    public Stack replaceAll(Stack stack) {
        stackChannelJpaRepository.deleteAllRows();
        List<StackChannelEntity> saved = stackChannelJpaRepository.saveAll(controlPanelEntityMapper.toEntities(stack));
        return controlPanelEntityMapper.toStack(saved);
    }
}

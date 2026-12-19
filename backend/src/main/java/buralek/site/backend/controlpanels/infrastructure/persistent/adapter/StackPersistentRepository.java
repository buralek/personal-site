package buralek.site.backend.controlpanels.infrastructure.persistent.adapter;

import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.port.StackRepository;
import org.springframework.stereotype.Component;

/**
 * Implements the domain's {@link StackRepository} port.
 *
 * <p>Stores nothing yet: no stack table exists, so a read fails and a write
 * is dropped.
 */
@Component
public class StackPersistentRepository implements StackRepository {

    @Override
    public Stack find() {
        throw new UnsupportedOperationException("The stack is not stored yet");
    }

    @Override
    public Stack replaceAll(Stack stack) {
        return stack;
    }
}

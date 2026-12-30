package buralek.site.backend.controlpanels.domain.port;

import buralek.site.backend.controlpanels.domain.model.Stack;

/**
 * Where the domain reads and replaces the stack channels. Infrastructure
 * implements it.
 */
public interface StackRepository {

    /** Every channel, in display order. */
    Stack find();

    /**
     * Replaces every channel with the given ones, kept in their order.
     *
     * @return the stack as stored
     */
    Stack replaceAll(Stack stack);
}

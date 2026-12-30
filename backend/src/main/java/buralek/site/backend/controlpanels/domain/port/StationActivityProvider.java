package buralek.site.backend.controlpanels.domain.port;

import buralek.site.backend.controlpanels.domain.model.StationActivity;

import java.util.Optional;

/**
 * Where the domain reads the panel's live readings. An adapter implements it
 * by calling GitHub.
 */
public interface StationActivityProvider {

    /**
     * The current station state and commit activity. Empty when the live
     * source cannot be read: the panel then shows its stored parts alone.
     */
    Optional<StationActivity> fetch();
}

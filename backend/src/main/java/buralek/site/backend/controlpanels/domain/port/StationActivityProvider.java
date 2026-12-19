package buralek.site.backend.controlpanels.domain.port;

import buralek.site.backend.controlpanels.domain.model.StationActivity;

/**
 * Where the domain reads the panel's live readings. An adapter implements it
 * by calling GitHub.
 */
public interface StationActivityProvider {

    /** The current station state and commit activity. */
    StationActivity fetch();
}

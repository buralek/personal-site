package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.port.StationActivityProvider;
import org.springframework.stereotype.Component;

/**
 * Implements the domain's {@link StationActivityProvider} port.
 *
 * <p>Reads nothing yet: no GitHub client exists, so a read fails.
 */
@Component
public class GithubStationActivityProvider implements StationActivityProvider {

    @Override
    public StationActivity fetch() {
        throw new UnsupportedOperationException("GitHub is not read yet");
    }
}

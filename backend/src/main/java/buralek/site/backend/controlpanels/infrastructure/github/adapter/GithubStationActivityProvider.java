package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.port.StationActivityProvider;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implements the domain's {@link StationActivityProvider} port with
 * {@link GithubStationActivityReader}'s cached answer.
 *
 * <p>A failed read answers empty, so the panel still shows its stored parts.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GithubStationActivityProvider implements StationActivityProvider {

    private final GithubStationActivityReader githubStationActivityReader;

    @Override
    public Optional<StationActivity> fetch() {
        try {
            return Optional.of(githubStationActivityReader.read());
        } catch (GithubUnavailableException e) {
            log.warn("GitHub could not be read: the station state and commit activity show no data", e);
            return Optional.empty();
        }
    }
}

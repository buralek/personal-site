package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GithubStationActivityProviderTest {

    @Mock
    private GithubStationActivityReader githubStationActivityReader;

    @InjectMocks
    private GithubStationActivityProvider provider;

    @Test
    @DisplayName("WHEN GitHub can be read, THEN the activity passes through")
    void fetch1() {
        StationActivity activity = new StationActivity(null, null);
        when(githubStationActivityReader.read()).thenReturn(activity);

        assertThat(provider.fetch()).containsSame(activity);
    }

    @Test
    @DisplayName("WHEN GitHub cannot be read, THEN it answers empty")
    void fetch2() {
        when(githubStationActivityReader.read()).thenThrow(new GithubUnavailableException("GitHub is down"));

        assertThat(provider.fetch()).isEmpty();
    }
}

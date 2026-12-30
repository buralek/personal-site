package buralek.site.backend.transmissions.application.config;

import buralek.site.backend.transmissions.application.properties.TransmissionsProperties;
import buralek.site.backend.transmissions.domain.model.TransmissionLimits;
import buralek.site.backend.transmissions.domain.model.TransmissionLimitsBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Turns {@link TransmissionsProperties} into the domain's
 * {@link TransmissionLimits}, so the domain never imports the application
 * layer.
 */
@Configuration
@EnableConfigurationProperties(TransmissionsProperties.class)
public class TransmissionsConfig {

    @Bean
    public TransmissionLimits transmissionLimits(TransmissionsProperties transmissionsProperties) {
        return new TransmissionLimitsBuilder()
                .senderPerWindow(transmissionsProperties.senderWindowLimit())
                .senderTotal(transmissionsProperties.senderTotalLimit())
                .sitePerWindow(transmissionsProperties.siteWindowLimit())
                .window(transmissionsProperties.window())
                .build();
    }
}

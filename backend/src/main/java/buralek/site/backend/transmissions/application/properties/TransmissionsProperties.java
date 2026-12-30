package buralek.site.backend.transmissions.application.properties;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Where transmissions go, and how many the station accepts. Every value is
 * required, so a missing one fails startup. The numbers are boxed, so a missing
 * one is {@code null} and not {@code 0}.
 *
 * <p>Spring keeps an unresolved placeholder, such as
 * {@code ${SITE_MAIL_RECIPIENT}}, as literal text. {@code @Email} rejects it,
 * so an unset environment variable fails startup too.
 *
 * @param from              the address the e-mails come from: the sending
 *                          account's own
 * @param recipient         the owner's address, where every transmission goes
 * @param window            how far back the two window limits look
 * @param senderWindowLimit the most one e-mail address may send within the
 *                          window
 * @param senderTotalLimit  the most one e-mail address may ever send
 * @param siteWindowLimit   the most the whole site sends within the window
 */
@Validated
@ConfigurationProperties("site.transmissions")
public record TransmissionsProperties(
        @NotBlank @Email String from,
        @NotBlank @Email String recipient,
        @NotNull Duration window,
        @NotNull @Positive Integer senderWindowLimit,
        @NotNull @Positive Integer senderTotalLimit,
        @NotNull @Positive Integer siteWindowLimit) {
}

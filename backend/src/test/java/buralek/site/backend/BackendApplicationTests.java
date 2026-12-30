package buralek.site.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = {
        "site.admin.token=test-admin-token-0123456789abcdef",
        "site.github.token=test_github_token",
        "site.github.owner=buralek",
        "site.github.repository=personal-site",
        "site.transmissions.from=station@example.test",
        "site.transmissions.recipient=owner@example.test",
        "site.cors.allowed-origins=http://localhost:4200"
})
@Import(TestcontainersConfiguration.class)
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }

}

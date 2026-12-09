package buralek.site.backend.common.security.application.filter;

import buralek.site.backend.common.security.application.properties.AdminTokenProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;

// Plain JUnit with servlet mocks: the filter is under test, not the chain
// around it. ContactsControllerTest covers the filter inside the real chain.
class AdminTokenAuthenticationFilterTest {

    private static final String TOKEN = "test-admin-token-0123456789abcdef";

    private final AdminTokenAuthenticationFilter filter =
            new AdminTokenAuthenticationFilter(new AdminTokenProperties(TOKEN));

    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final MockFilterChain filterChain = new MockFilterChain();

    // The holder is thread-bound, so a leftover owner would leak into the next test.
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("WHEN the request carries the configured bearer token, THEN it is authenticated as the owner")
    void doFilterInternal1() throws Exception {
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN);

        filter.doFilter(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getName()).isEqualTo(AdminTokenAuthenticationFilter.OWNER);
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_OWNER");
        assertThat(filterChain.getRequest()).isSameAs(request);
    }

    @Test
    @DisplayName("WHEN the bearer token is wrong, THEN the request stays anonymous and the chain continues")
    void doFilterInternal2() throws Exception {
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer wrong-token-0123456789abcdefghijkl");

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(filterChain.getRequest()).isSameAs(request);
    }

    @Test
    @DisplayName("WHEN the token is a prefix of the configured one, THEN the request stays anonymous")
    void doFilterInternal3() throws Exception {
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN.substring(0, TOKEN.length() - 1));

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("WHEN the Authorization header is missing, THEN the request stays anonymous and the chain continues")
    void doFilterInternal4() throws Exception {
        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(filterChain.getRequest()).isSameAs(request);
    }

    @Test
    @DisplayName("WHEN the header uses another scheme with the right token, THEN the request stays anonymous")
    void doFilterInternal5() throws Exception {
        request.addHeader(HttpHeaders.AUTHORIZATION, "Basic " + TOKEN);

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}

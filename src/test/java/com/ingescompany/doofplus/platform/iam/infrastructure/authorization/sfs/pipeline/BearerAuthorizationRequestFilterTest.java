package com.ingescompany.doofplus.platform.iam.infrastructure.authorization.sfs.pipeline;

import com.ingescompany.doofplus.platform.iam.infrastructure.tokens.jwt.BearerTokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The bearer filter authenticates the request without writing the JSON Web Token to the logs.
 */
@ExtendWith(OutputCaptureExtension.class)
class BearerAuthorizationRequestFilterTest {

    private static final String TOKEN = "header.payload-for-the-test.signature";
    private static final String USERNAME = "elena.paz@andinos.com.pe";

    private final BearerTokenService tokenService = mock(BearerTokenService.class);
    private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
    private final BearerAuthorizationRequestFilter filter = new BearerAuthorizationRequestFilter(tokenService, userDetailsService);

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatesAValidTokenWithoutLoggingIt(CapturedOutput output) throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(tokenService.getBearerTokenFrom(request)).thenReturn(TOKEN);
        when(tokenService.validateToken(TOKEN)).thenReturn(true);
        when(tokenService.getUsernameFromToken(TOKEN)).thenReturn(USERNAME);
        when(userDetailsService.loadUserByUsername(USERNAME))
                .thenReturn(User.withUsername(USERNAME).password("unused").authorities("ROLE_QA_MANAGER").build());

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo(USERNAME);
        assertThat(output.getAll()).doesNotContain(TOKEN);
    }

    @Test
    void doesNotLogAnInvalidToken(CapturedOutput output) throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(tokenService.getBearerTokenFrom(request)).thenReturn(TOKEN);
        when(tokenService.validateToken(TOKEN)).thenReturn(false);

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(output.getAll()).doesNotContain(TOKEN);
    }
}

package com.ingescompany.doofplus.platform.iam.application.internal.commandservices;

import com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.hashing.HashingService;
import com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.ingescompany.doofplus.platform.iam.domain.model.aggregates.User;
import com.ingescompany.doofplus.platform.iam.domain.model.commands.SignInCommand;
import com.ingescompany.doofplus.platform.iam.domain.model.entities.Role;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.Roles;
import com.ingescompany.doofplus.platform.iam.domain.repositories.InvitationRepository;
import com.ingescompany.doofplus.platform.iam.domain.repositories.RoleRepository;
import com.ingescompany.doofplus.platform.iam.domain.repositories.UserRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * US06, scenario 2: five wrong passwords or two-factor codes in a row lock the account for 15 minutes.
 */
class SignInLockoutTest {

    private static final String EMAIL = "elena.paz@andinos.com.pe";
    private static final Instant START = Instant.parse("2026-12-03T15:00:00Z");
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private static final HashingService HASHING = new HashingService() {
        @Override
        public String encode(CharSequence rawPassword) {
            return "hash:" + rawPassword;
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return ("hash:" + rawPassword).equals(encodedPassword);
        }
    };

    private UserRepository userRepository;
    private User user;
    private Instant now;

    @BeforeEach
    void setUp() {
        user = User.reconstitute(7L, EMAIL, "hash:Secret123", "Elena Paz", "qa", "Lima", "active", "none", 1L,
                "Laboratorios Andinos", "Ate plant", "hash:123456", Set.of(new Role(2L, Roles.ROLE_QA_SPECIALIST)));
        userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        now = START;
    }

    private Result<?, ApplicationError> signIn(String password, String code) {
        var tokenService = mock(TokenService.class);
        when(tokenService.generateToken(any())).thenReturn("jwt");
        var clock = Clock.fixed(now, LIMA);
        var service = new UserCommandServiceImpl(userRepository, HASHING, tokenService, mock(RoleRepository.class),
                mock(InvitationRepository.class), clock);
        return service.handle(new SignInCommand(EMAIL, password, code));
    }

    private static String reason(Result<?, ApplicationError> result) {
        assertThat(result).isInstanceOf(Result.Failure.class);
        return ((Result.Failure<?, ApplicationError>) result).error().details();
    }

    @Test
    void fiveWrongPasswordsLockTheAccount() {
        for (int attempt = 1; attempt <= 4; attempt++) {
            assertThat(reason(signIn("wrong", null))).isEqualTo(UserCommandServiceImpl.INVALID_CREDENTIALS);
        }
        assertThat(reason(signIn("wrong", null))).isEqualTo(UserCommandServiceImpl.ACCOUNT_LOCKED);
        assertThat(user.getLockedUntil()).isEqualTo(LocalDateTime.ofInstant(START, LIMA).plusMinutes(15));
        verify(userRepository, times(5)).saveSignInState(user);
    }

    @Test
    void aLockedAccountRejectsTheRightPasswordWithoutCheckingIt() {
        for (int attempt = 1; attempt <= 5; attempt++) signIn("wrong", null);

        assertThat(reason(signIn("Secret123", "123456"))).isEqualTo(UserCommandServiceImpl.ACCOUNT_LOCKED);
        now = START.plus(Duration.ofMinutes(14));
        assertThat(reason(signIn("Secret123", "123456"))).isEqualTo(UserCommandServiceImpl.ACCOUNT_LOCKED);
    }

    @Test
    void theAccountOpensAfterFifteenMinutesAndASuccessfulSignInClearsTheState() {
        for (int attempt = 1; attempt <= 5; attempt++) signIn("wrong", null);

        now = START.plus(Duration.ofMinutes(15));
        assertThat(signIn("Secret123", "123456")).isInstanceOf(Result.Success.class);
        assertThat(user.getFailedSignInAttempts()).isZero();
        assertThat(user.getLockedUntil()).isNull();
    }

    @Test
    void wrongTwoFactorCodesCountButAMissingCodeDoesNot() {
        for (int attempt = 1; attempt <= 10; attempt++) {
            assertThat(reason(signIn("Secret123", null))).isEqualTo(UserCommandServiceImpl.TWO_FACTOR_REQUIRED);
        }
        assertThat(user.getFailedSignInAttempts()).isZero();

        for (int attempt = 1; attempt <= 4; attempt++) {
            assertThat(reason(signIn("Secret123", "000000"))).isEqualTo(UserCommandServiceImpl.INVALID_TWO_FACTOR_CODE);
        }
        assertThat(reason(signIn("Secret123", "000000"))).isEqualTo(UserCommandServiceImpl.ACCOUNT_LOCKED);
    }

    @Test
    void aSuccessfulSignInStartsTheCountAgain() {
        for (int attempt = 1; attempt <= 4; attempt++) signIn("wrong", null);
        assertThat(signIn("Secret123", "123456")).isInstanceOf(Result.Success.class);

        for (int attempt = 1; attempt <= 4; attempt++) {
            assertThat(reason(signIn("wrong", null))).isEqualTo(UserCommandServiceImpl.INVALID_CREDENTIALS);
        }
        assertThat(user.isLocked(LocalDateTime.ofInstant(now, LIMA))).isFalse();
    }
}

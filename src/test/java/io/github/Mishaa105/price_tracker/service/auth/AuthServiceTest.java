package io.github.Mishaa105.price_tracker.service.auth;

import io.github.Mishaa105.price_tracker.dto.auth.LoginRequest;
import io.github.Mishaa105.price_tracker.dto.auth.LoginResponse;
import io.github.Mishaa105.price_tracker.dto.auth.RegisterRequest;
import io.github.Mishaa105.price_tracker.entity.Users;
import io.github.Mishaa105.price_tracker.enums.auth.Role;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest
{
    private static final String EMAIL = "player@example.com";
    private static final String PASSWORD = "player-password";
    private static final String PASSWORD_HASH = "encoded-password";

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void signUpSavesUserWithEncodedPasswordAndDefaultRole()
    {
        var request = new RegisterRequest("Player", EMAIL, PASSWORD);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD_HASH);

        authService.signUp(request);

        var savedUser = ArgumentCaptor.forClass(Users.class);
        verify(usersRepository).save(savedUser.capture());
        assertThat(savedUser.getValue()).extracting(Users::getEmail, Users::getName, Users::getPassword, Users::getRole)
                .containsExactly(EMAIL, "Player", PASSWORD_HASH, Role.USER);
    }

    @Test
    void signUpRejectsDuplicateEmail()
    {
        var request = new RegisterRequest("Player", EMAIL, PASSWORD);
        when(usersRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.signUp(request)).isInstanceOf(IllegalArgumentException.class);

        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void signUpRejectsPasswordExceedingUtf8ByteLimit()
    {
        var request = new RegisterRequest("Player", EMAIL, "я".repeat(37));

        assertThatThrownBy(() -> authService.signUp(request)).isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(passwordEncoder, usersRepository);
    }

    @Test
    void signInIssuesTokenForUserIdAndRole()
    {
        var request = new LoginRequest(EMAIL, PASSWORD);
        var user = new Users(EMAIL, PASSWORD_HASH, "Player", Role.ADMIN);
        var userId = UUID.randomUUID();
        user.setUserId(userId);
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
        when(jwtService.generateJwt(userId.toString(), Role.ADMIN.name())).thenReturn("token");

        LoginResponse response = authService.signIn(request);

        assertThat(response.token()).isEqualTo("token");
    }

    @Test
    void signInDoesNotIssueTokenForIncorrectPassword()
    {
        var request = new LoginRequest(EMAIL, "wrong-password");
        var user = new Users(EMAIL, PASSWORD_HASH, "Player", Role.USER);
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), PASSWORD_HASH)).thenReturn(false);

        LoginResponse response = authService.signIn(request);

        assertThat(response.token()).isNull();
        verifyNoInteractions(jwtService);
    }

    @Test
    void signInRejectsUnknownEmail()
    {
        var request = new LoginRequest(EMAIL, PASSWORD);
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.signIn(request)).isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(passwordEncoder, jwtService);
    }
}

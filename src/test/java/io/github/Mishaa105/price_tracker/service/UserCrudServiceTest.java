package io.github.Mishaa105.price_tracker.service;

import io.github.Mishaa105.price_tracker.dto.users.UserProfileResponse;
import io.github.Mishaa105.price_tracker.entity.Users;
import io.github.Mishaa105.price_tracker.enums.auth.Role;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.NoSuchElementException;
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
class UserCrudServiceTest
{
    private final UUID userId = UUID.randomUUID();
    private final Users user = new Users("player@example.com", "old-hash", "Player", Role.USER);

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserCrudService userCrudService;

    @Test
    void updateUserNameSavesNewName()
    {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(user));

        userCrudService.updateUserName(userId, "New name");

        assertThat(user.getName()).isEqualTo("New name");
        verify(usersRepository).save(user);
    }

    @Test
    void updateUserEmailSavesAvailableEmail()
    {
        String newEmail = "new@example.com";
        when(usersRepository.findById(userId)).thenReturn(Optional.of(user));

        userCrudService.updateUserEmail(userId, newEmail);

        assertThat(user.getEmail()).isEqualTo(newEmail);
        verify(usersRepository).save(user);
    }

    @Test
    void updateUserEmailRejectsDuplicateEmail()
    {
        String takenEmail = "taken@example.com";
        when(usersRepository.findById(userId)).thenReturn(Optional.of(user));
        when(usersRepository.existsByEmail(takenEmail)).thenReturn(true);

        assertThatThrownBy(() -> userCrudService.updateUserEmail(userId, takenEmail))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(user.getEmail()).isEqualTo("player@example.com");
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void updateUserPasswordSavesEncodedPassword()
    {
        String newPassword = "new-password";
        when(usersRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(newPassword)).thenReturn("new-hash");

        userCrudService.updateUserPassword(userId, newPassword);

        assertThat(user.getPassword()).isEqualTo("new-hash");
        verify(usersRepository).save(user);
    }

    @Test
    void updateUserPasswordRejectsOversizedPassword()
    {
        String oversizedPassword = "я".repeat(37);
        when(usersRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userCrudService.updateUserPassword(userId, oversizedPassword))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(passwordEncoder);
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void getUserProfileReturnsNameAndEmail()
    {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(user));

        UserProfileResponse profile = userCrudService.getUserProfile(userId);

        assertThat(profile).isEqualTo(new UserProfileResponse("Player", "player@example.com"));
    }

    @Test
    void getUserProfileRejectsUnknownUser()
    {
        when(usersRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userCrudService.getUserProfile(userId)).isInstanceOf(NoSuchElementException.class);
    }
}

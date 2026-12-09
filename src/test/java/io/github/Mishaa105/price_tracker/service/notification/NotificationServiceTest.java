package io.github.Mishaa105.price_tracker.service.notification;

import io.github.Mishaa105.price_tracker.entity.Notification;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.NotificationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest
{
    private static final long NOTIFICATION_ID = 42L;
    private final UUID userId = UUID.randomUUID();

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void readNotificationMarksUsersNotificationAsRead()
    {
        var notification = new Notification();
        when(notificationRepository.findByIdAndUserId_UserId(NOTIFICATION_ID, userId))
                .thenReturn(Optional.of(notification));

        notificationService.readNotification(NOTIFICATION_ID, userId);

        assertThat(notification.isRead()).isTrue();
        verify(notificationRepository).save(notification);
    }

    @Test
    void readNotificationReturnsNotFoundWhenUserCannotAccessIt()
    {
        when(notificationRepository.findByIdAndUserId_UserId(NOTIFICATION_ID, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.readNotification(NOTIFICATION_ID, userId)).isInstanceOfSatisfying(
                ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void deleteNotificationUsesBothNotificationIdAndUserId()
    {
        when(notificationRepository.deleteByIdAndUserId_UserId(NOTIFICATION_ID, userId)).thenReturn(1L);

        notificationService.deleteNotification(NOTIFICATION_ID, userId);

        verify(notificationRepository).deleteByIdAndUserId_UserId(NOTIFICATION_ID, userId);
    }

    @Test
    void deleteNotificationRejectsMissingNotification()
    {
        when(notificationRepository.deleteByIdAndUserId_UserId(NOTIFICATION_ID, userId)).thenReturn(0L);

        assertThatThrownBy(() -> notificationService.deleteNotification(NOTIFICATION_ID, userId))
                .isInstanceOf(EntityNotFoundException.class);
    }
}

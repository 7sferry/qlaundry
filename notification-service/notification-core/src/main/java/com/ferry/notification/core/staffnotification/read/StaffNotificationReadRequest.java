package com.ferry.notification.core.staffnotification.read;

import com.ferry.notification.core.tools.NotificationValidation;
import jakarta.validation.constraints.NotBlank;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffNotificationReadRequest(@NotBlank String notificationId) implements NotificationValidation{
}

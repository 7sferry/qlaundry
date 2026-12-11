package com.ferry.notification.core.staffnotification.promotionexportfinished;

import com.ferry.notification.core.tools.NotificationValidation;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportNotificationRequest(
	@NotBlank String eventId,
	@NotBlank String tenantId,
	@NotNull StaffNotificationType type,
	@NotBlank String exportId,
	@NotBlank String label,
	@NotBlank String staffId,
	String staffName) implements NotificationValidation{
}

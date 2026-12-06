package com.ferry.notification.core.staffnotification.assigned;

import com.ferry.notification.core.tools.NotificationValidation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffAssignedNotificationRequest(
	@NotBlank String eventId,
	@NotBlank String tenantId,
	@NotBlank String orderId,
	@NotBlank String orderNumber,
	@NotEmpty List<String> staffIds,
	@NotBlank String assignedBy,
	String assignedByName) implements NotificationValidation{
}

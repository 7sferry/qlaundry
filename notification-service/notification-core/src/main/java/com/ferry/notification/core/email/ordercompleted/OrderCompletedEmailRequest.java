package com.ferry.notification.core.email.ordercompleted;

import com.ferry.notification.core.tools.NotificationValidation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderCompletedEmailRequest(
	@NotBlank String triggerId,
	@NotBlank String recipient,
	@NotBlank String orderNumber,
	String tenantName,
	@NotBlank String customerName,
	@NotBlank String serviceName,
	@NotNull BigDecimal totalPrice,
	@NotNull Instant completedAt,
	@NotNull ZoneId timeZone) implements NotificationValidation{
}

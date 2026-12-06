package com.ferry.order.domain.notification;

import com.ferry.order.domain.common.exception.InvalidOrderStateException;
import lombok.Builder;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record OrderNotificationEvent(
	String id,
	OrderNotificationType type,
	String tenantId,
	String referenceId,
	String payload,
	OrderNotificationEventStatus status,
	Instant occurredAt,
	int attempts,
	String lastError,
	Integer version,
	boolean deleted,
	Instant createdAt,
	String createdBy,
	Instant updatedAt,
	String updatedBy){
	public static final int LAST_ERROR_MAX_LENGTH = 1000;

	public OrderNotificationEvent{
		if(type == null || status == null){
			throw new InvalidOrderStateException("Notification event type and status must not be null");
		}
		if(tenantId == null || tenantId.isBlank()){
			throw new InvalidOrderStateException("Tenant id must not be blank");
		}
		if(referenceId == null || referenceId.isBlank()){
			throw new InvalidOrderStateException("Notification event reference id must not be blank");
		}
		if(payload == null || payload.isBlank()){
			throw new InvalidOrderStateException("Notification event payload must not be blank");
		}
		if(attempts < 0){
			throw new InvalidOrderStateException("Notification event attempts must not be negative");
		}
		if(lastError != null && lastError.length() > LAST_ERROR_MAX_LENGTH){
			lastError = lastError.substring(0, LAST_ERROR_MAX_LENGTH);
		}
	}

	public static OrderNotificationEvent create(OrderNotificationType type, String tenantId, String referenceId,
	                                            String payload, String createdBy){
		Instant now = Instant.now();
		return new OrderNotificationEvent(null, type, tenantId, referenceId, payload,
				OrderNotificationEventStatus.CREATED, now, 0, null, null, false, now, createdBy, now, createdBy);
	}

	public OrderNotificationEvent recordFailure(String error, String updatedBy){
		return toBuilder().attempts(attempts + 1).lastError(error).updatedBy(updatedBy).updatedAt(Instant.now())
				.build();
	}

}

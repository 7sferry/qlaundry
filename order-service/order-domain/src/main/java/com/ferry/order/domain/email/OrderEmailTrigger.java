package com.ferry.order.domain.email;

import com.ferry.order.domain.common.Email;
import com.ferry.order.domain.common.exception.InvalidOrderStateException;
import lombok.Builder;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record OrderEmailTrigger(
	String id,
	OrderEmailTriggerType type,
	String tenantId,
	String referenceId,
	Email recipient,
	String payload,
	OrderEmailTriggerStatus status,
	int attempts,
	String lastError,
	Integer version,
	boolean deleted,
	Instant createdAt,
	String createdBy,
	Instant updatedAt,
	String updatedBy){
	public static final int LAST_ERROR_MAX_LENGTH = 1000;

	public OrderEmailTrigger{
		if(type == null || status == null){
			throw new InvalidOrderStateException("Email trigger type and status must not be null");
		}
		if(recipient == null){
			throw new InvalidOrderStateException("Email trigger recipient must not be null");
		}
		if(tenantId == null || tenantId.isBlank()){
			throw new InvalidOrderStateException("Tenant id must not be blank");
		}
		if(referenceId == null || referenceId.isBlank()){
			throw new InvalidOrderStateException("Email trigger reference id must not be blank");
		}
		if(payload == null || payload.isBlank()){
			throw new InvalidOrderStateException("Email trigger payload must not be blank");
		}
		if(attempts < 0){
			throw new InvalidOrderStateException("Email trigger attempts must not be negative");
		}
		if(lastError != null && lastError.length() > LAST_ERROR_MAX_LENGTH){
			lastError = lastError.substring(0, LAST_ERROR_MAX_LENGTH);
		}
	}

	public static OrderEmailTrigger create(OrderEmailTriggerType type, String tenantId, String referenceId,
	                                       Email recipient, String payload, String createdBy){
		Instant now = Instant.now();
		return new OrderEmailTrigger(null, type, tenantId, referenceId, recipient, payload,
				OrderEmailTriggerStatus.CREATED, 0, null, null, false, now, createdBy, now, createdBy);
	}

	public OrderEmailTrigger recordFailure(String error, String updatedBy){
		return toBuilder().attempts(attempts + 1).lastError(error).updatedBy(updatedBy).updatedAt(Instant.now())
				.build();
	}

	public String recipientValue(){
		return recipient.value();
	}

}

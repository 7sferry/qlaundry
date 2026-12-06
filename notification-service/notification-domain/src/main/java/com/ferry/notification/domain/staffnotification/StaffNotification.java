package com.ferry.notification.domain.staffnotification;

import com.ferry.notification.domain.exception.InvalidaNotificationStateException;
import lombok.Builder;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record StaffNotification(
	String id,
	String eventId,
	String tenantId,
	String staffId,
	StaffNotificationType type,
	String referenceId,
	String referenceNumber,
	String actorId,
	String actorName,
	Instant readAt,
	Integer version,
	Instant createdAt,
	Instant updatedAt){
	public static final int ACTOR_NAME_MAX_LENGTH = 100;

	public StaffNotification{
		if(type == null){
			throw new InvalidaNotificationStateException("Notification type must not be null");
		}
		requireText(eventId, "Notification event id");
		requireText(tenantId, "Tenant id");
		requireText(staffId, "Staff id");
		requireText(referenceId, "Notification reference id");
		requireText(referenceNumber, "Notification reference number");
		requireText(actorId, "Notification actor id");
		if(actorName != null && actorName.length() > ACTOR_NAME_MAX_LENGTH){
			actorName = actorName.substring(0, ACTOR_NAME_MAX_LENGTH);
		}
	}

	public static StaffNotification deliver(String eventId, String tenantId, String staffId, StaffNotificationType type,
	                                        String referenceId, String referenceNumber, String actorId,
	                                        String actorName){
		Instant now = Instant.now();
		return new StaffNotification(null, eventId, tenantId, staffId, type, referenceId, referenceNumber, actorId,
				actorName, null, null, now, now);
	}

	public StaffNotification markRead(){
		Instant now = Instant.now();
		return toBuilder().readAt(now).updatedAt(now).build();
	}

	public boolean read(){
		return readAt != null;
	}

	public boolean selfAssigned(){
		return actorId.equals(staffId);
	}

	public short typeIdValue(){
		return type.getValue();
	}

	private static void requireText(String value, String label){
		if(value == null || value.isBlank()){
			throw new InvalidaNotificationStateException(label + " must not be blank");
		}
	}

}

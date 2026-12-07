package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.domain.staffnotification.StaffNotification;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffNotificationPushMessage(
	String notificationId,
	String tenantId,
	String staffId,
	String type,
	String referenceId,
	String referenceNumber,
	String actorName,
	boolean selfAssigned,
	boolean read,
	long createdAt){

	public static StaffNotificationPushMessage from(StaffNotification notification){
		return new StaffNotificationPushMessage(notification.id(), notification.tenantId(), notification.staffId(),
				notification.type().name(), notification.referenceId(), notification.referenceNumber(),
				notification.actorName(), notification.selfAssigned(), notification.read(),
				notification.createdAt().toEpochMilli());
	}

}

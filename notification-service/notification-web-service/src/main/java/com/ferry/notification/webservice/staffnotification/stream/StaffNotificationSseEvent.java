package com.ferry.notification.webservice.staffnotification.stream;

import com.ferry.notification.gateway.staffnotification.StaffNotificationPushMessage;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffNotificationSseEvent(
	String notificationId,
	String type,
	String orderId,
	String orderNumber,
	String actorName,
	boolean selfAssigned,
	boolean read,
	long createdAt){

	public static StaffNotificationSseEvent from(StaffNotificationPushMessage message){
		return new StaffNotificationSseEvent(message.notificationId(), message.type(), message.orderId(),
				message.orderNumber(), message.actorName(), message.selfAssigned(), message.read(),
				message.createdAt());
	}

}

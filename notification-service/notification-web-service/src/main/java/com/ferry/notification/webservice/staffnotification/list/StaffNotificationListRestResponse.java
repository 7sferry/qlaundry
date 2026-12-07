package com.ferry.notification.webservice.staffnotification.list;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffNotificationListRestResponse(List<Notification> notifications, String nextCursor, String prevCursor){
	public record Notification(String notificationId, String type, String referenceId, String referenceNumber,
	                           String actorName, boolean selfAssigned, boolean read, long createdAt){
	}
}

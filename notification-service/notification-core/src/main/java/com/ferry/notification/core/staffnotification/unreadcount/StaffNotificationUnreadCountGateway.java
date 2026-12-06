package com.ferry.notification.core.staffnotification.unreadcount;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationUnreadCountGateway{
	long countUnread(String tenantId, String staffId);
}

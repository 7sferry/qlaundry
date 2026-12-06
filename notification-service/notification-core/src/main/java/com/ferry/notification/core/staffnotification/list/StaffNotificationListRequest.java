package com.ferry.notification.core.staffnotification.list;

import com.ferry.notification.core.tools.NotificationValidation;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffNotificationListRequest(
	String after,
	String before,
	Integer pageSize) implements NotificationValidation{
}

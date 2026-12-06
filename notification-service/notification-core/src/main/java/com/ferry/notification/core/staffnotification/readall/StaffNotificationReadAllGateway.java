package com.ferry.notification.core.staffnotification.readall;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationReadAllGateway{
	int markAllRead(String tenantId, String staffId, Instant readAt);
}

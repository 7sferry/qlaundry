package com.ferry.notification.core.staffnotification.read;

import com.ferry.notification.domain.staffnotification.StaffNotification;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationReadGateway{
	Optional<StaffNotification> findById(String notificationId, String tenantId, String staffId);

	StaffNotification save(StaffNotification notification);
}

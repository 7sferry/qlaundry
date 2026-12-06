package com.ferry.notification.core.staffnotification.assigned;

import com.ferry.notification.domain.staffnotification.StaffNotification;

import java.util.List;
import java.util.Set;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffAssignedNotificationGateway{
	Set<String> findDeliveredStaffIds(String eventId);

	List<StaffNotification> saveAll(List<StaffNotification> notifications);
}

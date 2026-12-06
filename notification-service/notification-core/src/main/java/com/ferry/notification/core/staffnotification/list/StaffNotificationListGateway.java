package com.ferry.notification.core.staffnotification.list;

import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationFilter;
import com.ferry.utils.pagination.CursorFetch;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationListGateway{
	CursorFetch<StaffNotification> findByFilter(StaffNotificationFilter filter);
}

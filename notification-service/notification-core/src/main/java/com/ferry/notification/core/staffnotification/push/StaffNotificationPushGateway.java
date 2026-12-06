package com.ferry.notification.core.staffnotification.push;

import com.ferry.notification.domain.staffnotification.StaffNotification;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationPushGateway{
	void push(List<StaffNotification> notifications);
}

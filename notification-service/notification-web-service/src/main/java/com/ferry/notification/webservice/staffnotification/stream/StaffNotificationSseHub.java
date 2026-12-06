package com.ferry.notification.webservice.staffnotification.stream;

import com.ferry.notification.gateway.staffnotification.StaffNotificationPushMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationSseHub{
	SseEmitter subscribe(String tenantId, String staffId);

	void send(StaffNotificationPushMessage message);

	void heartbeat();
}

package com.ferry.order.core.notification;

import com.ferry.order.domain.notification.OrderNotificationEvent;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderNotificationPublisher{
	OrderNotificationEvent save(OrderNotificationDraft draft);

	void publish(OrderNotificationEvent event);
}

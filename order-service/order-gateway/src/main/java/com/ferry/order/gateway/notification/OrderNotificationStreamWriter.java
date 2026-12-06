package com.ferry.order.gateway.notification;

import com.ferry.order.domain.notification.OrderNotificationEvent;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderNotificationStreamWriter{
	void append(OrderNotificationEvent event);

	void markPublished(OrderNotificationEvent event, String updatedBy);

	String streamOf(OrderNotificationEvent event);
}

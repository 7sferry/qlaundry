package com.ferry.order.core.notification.sweep;

import com.ferry.order.domain.notification.OrderNotificationEvent;

import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderNotificationOutboxSweepGateway{
	List<OrderNotificationEvent> findUnpublishedCreatedBefore(Instant cutoff, int limit);

	void republish(OrderNotificationEvent event);

	void recordFailure(OrderNotificationEvent event);
}

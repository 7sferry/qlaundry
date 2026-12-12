package com.ferry.order.core.email.sweep;

import com.ferry.order.domain.email.OrderEmailTrigger;

import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderEmailOutboxSweepGateway{
	List<OrderEmailTrigger> findUnpublishedCreatedBefore(Instant cutoff, int limit);

	void republish(OrderEmailTrigger trigger);

	void recordFailure(OrderEmailTrigger trigger);
}

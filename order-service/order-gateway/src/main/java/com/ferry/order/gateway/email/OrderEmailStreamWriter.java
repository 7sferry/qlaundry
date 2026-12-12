package com.ferry.order.gateway.email;

import com.ferry.order.domain.email.OrderEmailTrigger;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderEmailStreamWriter{
	void append(OrderEmailTrigger trigger);

	void markPublished(OrderEmailTrigger trigger, String updatedBy);

	String streamOf(OrderEmailTrigger trigger);
}

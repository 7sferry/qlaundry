package com.ferry.order.core.email;

import com.ferry.order.domain.email.OrderEmailTrigger;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderEmailPublisher{
	OrderEmailTrigger save(OrderEmailDraft draft);

	void publish(OrderEmailTrigger trigger);
}

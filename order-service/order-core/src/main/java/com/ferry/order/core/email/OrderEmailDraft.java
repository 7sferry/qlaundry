package com.ferry.order.core.email;

import com.ferry.order.domain.common.Email;
import com.ferry.order.domain.email.OrderEmailTriggerType;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderEmailDraft(
	OrderEmailTriggerType type,
	String tenantId,
	String referenceId,
	Email recipient,
	Object payload,
	String actor){

	public static OrderEmailDraft orderCompleted(OrderCompletedEmailMessage message, Email recipient, String actor){
		return new OrderEmailDraft(OrderEmailTriggerType.ORDER_COMPLETED, message.tenantId(), message.orderId(),
				recipient, message, actor);
	}

}

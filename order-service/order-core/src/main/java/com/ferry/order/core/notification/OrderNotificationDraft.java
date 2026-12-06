package com.ferry.order.core.notification;

import com.ferry.order.domain.notification.OrderNotificationType;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderNotificationDraft(
	OrderNotificationType type,
	String tenantId,
	String referenceId,
	Object payload,
	String actor){

	public static OrderNotificationDraft staffAssigned(OrderStaffAssignedMessage message, String actor){
		return new OrderNotificationDraft(OrderNotificationType.ORDER_STAFF_ASSIGNED, message.tenantId(),
				message.orderId(), message, actor);
	}

}

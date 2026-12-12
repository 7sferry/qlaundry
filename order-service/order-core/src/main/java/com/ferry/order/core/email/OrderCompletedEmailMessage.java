package com.ferry.order.core.email;

import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.token.OrderAuthPrincipal;

import java.math.BigDecimal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderCompletedEmailMessage(
	String orderId,
	String orderNumber,
	String tenantId,
	String tenantName,
	String customerName,
	String serviceName,
	BigDecimal totalPrice,
	long completedAt,
	String timeZone){

	public static OrderCompletedEmailMessage from(Order order, OrderAuthPrincipal principal){
		return new OrderCompletedEmailMessage(order.id(), order.orderNumberValue(), order.tenantId(),
				principal.tenantName(), order.customerNameValue(), order.serviceName(), order.totalPrice().value(),
				order.completedAt().toEpochMilli(), principal.timeZone().getId());
	}

}

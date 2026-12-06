package com.ferry.order.core.notification;

import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.token.OrderAuthPrincipal;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderStaffAssignedMessage(
	String orderId,
	String orderNumber,
	String tenantId,
	List<String> staffIds,
	String assignedBy,
	String assignedByName,
	long assignedAt){

	public static OrderStaffAssignedMessage from(Order order, Collection<String> staffIds, OrderAuthPrincipal principal){
		return new OrderStaffAssignedMessage(order.id(), order.orderNumberValue(), order.tenantId(),
				List.copyOf(staffIds), principal.userId(), principal.fullName(), Instant.now().toEpochMilli());
	}

}

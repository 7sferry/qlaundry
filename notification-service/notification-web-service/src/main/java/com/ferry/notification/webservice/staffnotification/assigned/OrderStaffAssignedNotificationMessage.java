package com.ferry.notification.webservice.staffnotification.assigned;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderStaffAssignedNotificationMessage(
	String orderId,
	String orderNumber,
	String tenantId,
	List<String> staffIds,
	String assignedBy,
	String assignedByName,
	long assignedAt){
}

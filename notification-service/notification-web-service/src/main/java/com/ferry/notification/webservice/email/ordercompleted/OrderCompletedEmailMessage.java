package com.ferry.notification.webservice.email.ordercompleted;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@JsonIgnoreProperties(ignoreUnknown = true)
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
}

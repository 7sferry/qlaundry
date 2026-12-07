package com.ferry.analytics.domain.export;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record OrderExportRow(
	String orderNumber,
	String customerName,
	String serviceName,
	String unit,
	BigDecimal unitPrice,
	int quantity,
	Double weightKg,
	BigDecimal subtotal,
	BigDecimal discount,
	BigDecimal totalPrice,
	String priority,
	String status,
	List<String> promoCodes,
	Instant createdAt,
	Instant completedAt){
	public OrderExportRow{
		promoCodes = promoCodes == null ? List.of() : List.copyOf(promoCodes);
	}
}

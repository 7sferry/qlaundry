package com.ferry.analytics.domain.export;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record PromotionExportRow(
	String code,
	String name,
	String type,
	boolean active,
	boolean combinable,
	Integer usageLimit,
	Instant startAt,
	Instant endAt,
	long redemptions,
	BigDecimal discount,
	BigDecimal revenue){
	public PromotionExportRow{
		discount = discount == null ? BigDecimal.ZERO : discount;
		revenue = revenue == null ? BigDecimal.ZERO : revenue;
	}
}

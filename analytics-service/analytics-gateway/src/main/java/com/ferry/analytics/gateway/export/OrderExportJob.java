package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportJob(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	String from,
	String to,
	String timeZone,
	String status,
	int attempts,
	long rowCount,
	boolean truncated,
	long requestedAt,
	Long finishedAt,
	long expiresAt){

	public static OrderExportJob construct(OrderExport export){
		return new OrderExportJob(export.exportId(), export.tenantId(), export.staffId(), export.staffName(),
				export.from().toString(), export.to().toString(), export.timeZone().getId(), export.status().name(),
				export.attempts(), export.rowCount(), export.truncated(), export.requestedAt().toEpochMilli(),
				export.finishedAt() == null ? null : export.finishedAt().toEpochMilli(),
				export.expiresAt().toEpochMilli());
	}

	public OrderExport construct(){
		return new OrderExport(exportId, tenantId, staffId, staffName, LocalDate.parse(from), LocalDate.parse(to),
				ZoneId.of(timeZone), OrderExportStatus.valueOf(status), attempts, rowCount, truncated,
				Instant.ofEpochMilli(requestedAt), finishedAt == null ? null : Instant.ofEpochMilli(finishedAt),
				Instant.ofEpochMilli(expiresAt));
	}
}

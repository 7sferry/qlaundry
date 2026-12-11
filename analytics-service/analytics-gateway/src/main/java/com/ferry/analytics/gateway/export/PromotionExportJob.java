package com.ferry.analytics.gateway.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportDelimiter;
import com.ferry.analytics.domain.export.PromotionExportFormat;
import com.ferry.analytics.domain.export.PromotionExportStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@JsonIgnoreProperties(ignoreUnknown = true)
public record PromotionExportJob(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	String from,
	String to,
	String format,
	String delimiter,
	String timeZone,
	String status,
	int attempts,
	long rowCount,
	long requestedAt,
	Long finishedAt,
	long expiresAt){

	public static PromotionExportJob construct(PromotionExport export){
		return new PromotionExportJob(export.exportId(), export.tenantId(), export.staffId(), export.staffName(),
				export.from().toString(), export.to().toString(), export.format().name(), export.delimiter().name(),
				export.timeZone().getId(), export.status().name(), export.attempts(), export.rowCount(),
				export.requestedAt().toEpochMilli(),
				export.finishedAt() == null ? null : export.finishedAt().toEpochMilli(),
				export.expiresAt().toEpochMilli());
	}

	public PromotionExport construct(){
		return new PromotionExport(exportId, tenantId, staffId, staffName, LocalDate.parse(from),
				LocalDate.parse(to), format == null ? null : PromotionExportFormat.valueOf(format),
				delimiter == null ? null : PromotionExportDelimiter.valueOf(delimiter), ZoneId.of(timeZone),
				PromotionExportStatus.valueOf(status), attempts, rowCount, Instant.ofEpochMilli(requestedAt),
				finishedAt == null ? null : Instant.ofEpochMilli(finishedAt), Instant.ofEpochMilli(expiresAt));
	}
}

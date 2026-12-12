package com.ferry.analytics.gateway.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFilter;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExportJob(
	String exportId,
	String kind,
	String tenantId,
	String staffId,
	String staffName,
	String from,
	String to,
	String format,
	String delimiter,
	String filter,
	String timeZone,
	String status,
	int attempts,
	long rowCount,
	long requestedAt,
	Long finishedAt,
	long expiresAt){

	public static ExportJob construct(Export export, String filter){
		return new ExportJob(export.exportId(), export.kind().name(), export.tenantId(), export.staffId(), export.staffName(),
				export.from().toString(), export.to().toString(), export.format().name(), export.delimiter().name(),
				filter, export.timeZone().getId(), export.status().name(), export.attempts(), export.rowCount(),
				export.requestedAt().toEpochMilli(),
				export.finishedAt() == null ? null : export.finishedAt().toEpochMilli(),
				export.expiresAt().toEpochMilli());
	}

	public Export construct(ExportKind kind, ExportFilter filter){
		return new Export(exportId, kind, tenantId, staffId, staffName, LocalDate.parse(from), LocalDate.parse(to),
				format == null ? null : ExportFormat.valueOf(format),
				delimiter == null ? null : ExportDelimiter.valueOf(delimiter), filter, ZoneId.of(timeZone),
				ExportStatus.valueOf(status), attempts, rowCount,
				Instant.ofEpochMilli(requestedAt), finishedAt == null ? null : Instant.ofEpochMilli(finishedAt),
				Instant.ofEpochMilli(expiresAt));
	}
}

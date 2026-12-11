package com.ferry.analytics.domain.export;

import com.ferry.analytics.domain.common.exception.InvalidAnalyticStateException;
import lombok.Builder;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record PromotionExport(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	LocalDate from,
	LocalDate to,
	PromotionExportFormat format,
	PromotionExportDelimiter delimiter,
	ZoneId timeZone,
	PromotionExportStatus status,
	int attempts,
	long rowCount,
	Instant requestedAt,
	Instant finishedAt,
	Instant expiresAt){
	public static final Duration LIFETIME = Duration.ofDays(1);
	public static final int MAX_ATTEMPTS = 3;
	public static final int MAX_RANGE_DAYS = 366;
	public static final String FOLDER = "report/";

	public PromotionExport{
		requireText(exportId, "Export id");
		requireText(tenantId, "Tenant id");
		requireText(staffId, "Staff id");
		if(from == null || to == null){
			throw new InvalidAnalyticStateException("Export dates must not be null");
		}
		if(to.isBefore(from)){
			throw new InvalidAnalyticStateException("The export start date must not be after its end date");
		}
		if(ChronoUnit.DAYS.between(from, to) + 1 > MAX_RANGE_DAYS){
			throw new InvalidAnalyticStateException("A promotion export can cover at most " + MAX_RANGE_DAYS +
					" days");
		}
		if(status == null){
			throw new InvalidAnalyticStateException("Export status must not be null");
		}
		if(requestedAt == null || expiresAt == null){
			throw new InvalidAnalyticStateException("Export timestamps must not be null");
		}
		if(attempts < 0 || rowCount < 0){
			throw new InvalidAnalyticStateException("Export counters must not be negative");
		}
		format = format == null ? PromotionExportFormat.XLSX : format;
		delimiter = delimiter == null ? PromotionExportDelimiter.COMMA : delimiter;
		timeZone = timeZone == null ? ZoneOffset.UTC : timeZone;
	}

	public static PromotionExport request(String exportId, String tenantId, String staffId, String staffName,
	                                      LocalDate from, LocalDate to, PromotionExportFormat format,
	                                      PromotionExportDelimiter delimiter, ZoneId timeZone, Instant now){
		return new PromotionExport(exportId, tenantId, staffId, staffName, from, to, format, delimiter, timeZone,
				PromotionExportStatus.PENDING, 0, 0, now, null, now.plus(LIFETIME));
	}

	public PromotionExport start(){
		return toBuilder().status(PromotionExportStatus.RUNNING).attempts(attempts + 1).build();
	}

	public PromotionExport ready(long rowCount, Instant now){
		return toBuilder().status(PromotionExportStatus.READY).rowCount(rowCount).finishedAt(now).build();
	}

	public PromotionExport fail(Instant now){
		return toBuilder().status(PromotionExportStatus.FAILED).finishedAt(now).build();
	}

	public boolean finished(){
		return status == PromotionExportStatus.READY || status == PromotionExportStatus.FAILED;
	}

	public boolean exhausted(){
		return attempts >= MAX_ATTEMPTS;
	}

	public boolean expired(Instant now){
		return !now.isBefore(expiresAt);
	}

	public boolean ownedBy(String tenantId, String staffId){
		return this.tenantId.equals(tenantId) && this.staffId.equals(staffId);
	}

	public Instant fromInstant(){
		return from.atStartOfDay(timeZone).toInstant();
	}

	public Instant toExclusiveInstant(){
		return to.plusDays(1).atStartOfDay(timeZone).toInstant();
	}

	public String objectKey(){
		return FOLDER + tenantId + '/' + exportId + format.getExtension();
	}

	public String fileName(){
		return "promotions-" + from + "-to-" + to + format.getExtension();
	}

	public String label(){
		return from + " to " + to;
	}

	private static void requireText(String value, String label){
		if(value == null || value.isBlank()){
			throw new InvalidAnalyticStateException(label + " must not be blank");
		}
	}
}

package com.ferry.analytics.core.export.order.create;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import com.ferry.analytics.domain.export.OrderExportDelimiter;
import com.ferry.analytics.domain.export.OrderExportFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportCreateRequest(@NotNull LocalDate from, @NotNull LocalDate to, OrderExportFormat format,
                                       OrderExportDelimiter delimiter) implements AnalyticsValidation{
	public OrderExportFormat formatOrDefault(){
		return format == null ? OrderExportFormat.XLSX : format;
	}

	public OrderExportDelimiter delimiterOrDefault(){
		return delimiter == null ? OrderExportDelimiter.COMMA : delimiter;
	}
}

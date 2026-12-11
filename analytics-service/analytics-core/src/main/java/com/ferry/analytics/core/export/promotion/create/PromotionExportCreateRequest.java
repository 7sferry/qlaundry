package com.ferry.analytics.core.export.promotion.create;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import com.ferry.analytics.domain.export.PromotionExportDelimiter;
import com.ferry.analytics.domain.export.PromotionExportFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportCreateRequest(@NotNull LocalDate from, @NotNull LocalDate to,
                                           PromotionExportFormat format, PromotionExportDelimiter delimiter)
		implements AnalyticsValidation{
	public PromotionExportFormat formatOrDefault(){
		return format == null ? PromotionExportFormat.XLSX : format;
	}

	public PromotionExportDelimiter delimiterOrDefault(){
		return delimiter == null ? PromotionExportDelimiter.COMMA : delimiter;
	}
}

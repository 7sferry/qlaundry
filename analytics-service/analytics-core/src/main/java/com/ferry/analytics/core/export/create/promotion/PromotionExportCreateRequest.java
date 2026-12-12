package com.ferry.analytics.core.export.create.promotion;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportCreateRequest(@NotNull LocalDate from, @NotNull LocalDate to, ExportFormat format,
                                           ExportDelimiter delimiter) implements AnalyticsValidation{
}

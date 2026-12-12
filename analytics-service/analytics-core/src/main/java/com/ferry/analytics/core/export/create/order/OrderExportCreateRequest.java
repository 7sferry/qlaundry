package com.ferry.analytics.core.export.create.order;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportCreateRequest(@NotNull LocalDate from, @NotNull LocalDate to, ExportFormat format,
                                       ExportDelimiter delimiter, List<String> serviceIds)
		implements AnalyticsValidation{
}

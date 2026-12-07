package com.ferry.analytics.core.export.order.create;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportCreateRequest(@NotNull LocalDate from, @NotNull LocalDate to) implements AnalyticsValidation{
}

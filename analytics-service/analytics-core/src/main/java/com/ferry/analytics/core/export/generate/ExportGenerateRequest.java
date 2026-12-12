package com.ferry.analytics.core.export.generate;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import jakarta.validation.constraints.NotBlank;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportGenerateRequest(@NotBlank String exportId) implements AnalyticsValidation{
}

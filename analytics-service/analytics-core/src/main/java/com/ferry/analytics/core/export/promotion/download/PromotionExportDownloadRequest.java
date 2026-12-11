package com.ferry.analytics.core.export.promotion.download;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import jakarta.validation.constraints.NotBlank;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportDownloadRequest(@NotBlank String exportId) implements AnalyticsValidation{
}

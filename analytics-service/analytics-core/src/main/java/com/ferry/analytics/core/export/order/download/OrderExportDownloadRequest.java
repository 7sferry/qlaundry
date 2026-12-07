package com.ferry.analytics.core.export.order.download;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import jakarta.validation.constraints.NotBlank;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportDownloadRequest(@NotBlank String exportId) implements AnalyticsValidation{
}

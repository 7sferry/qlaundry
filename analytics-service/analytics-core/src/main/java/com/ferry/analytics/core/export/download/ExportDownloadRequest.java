package com.ferry.analytics.core.export.download;

import com.ferry.analytics.core.tools.AnalyticsValidation;
import com.ferry.analytics.domain.export.ExportKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportDownloadRequest(@NotNull ExportKind kind, @NotBlank String exportId) implements AnalyticsValidation{
}

package com.ferry.analytics.core.export.create;

import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFilter;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;

import java.time.LocalDate;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportCreator{
	Export create(AnalyticsAuthPrincipal principal, ExportKind kind, LocalDate from, LocalDate to, ExportFormat format,
	              ExportDelimiter delimiter, ExportFilter filter);
}

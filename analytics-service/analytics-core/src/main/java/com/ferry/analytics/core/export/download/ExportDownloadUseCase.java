package com.ferry.analytics.core.export.download;

import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportDownloadUseCase{
	void execute(ExportDownloadRequest request, AnalyticsAuthPrincipal principal, ExportDownloadPresenter presenter);
}

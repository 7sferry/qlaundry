package com.ferry.analytics.core.export.order.download;

import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportDownloadUseCase{
	void execute(OrderExportDownloadRequest request, AnalyticsAuthPrincipal principal,
	             OrderExportDownloadPresenter presenter);
}

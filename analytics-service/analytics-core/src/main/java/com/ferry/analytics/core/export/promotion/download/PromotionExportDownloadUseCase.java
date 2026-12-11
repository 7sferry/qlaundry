package com.ferry.analytics.core.export.promotion.download;

import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportDownloadUseCase{
	void execute(PromotionExportDownloadRequest request, AnalyticsAuthPrincipal principal,
	             PromotionExportDownloadPresenter presenter);
}

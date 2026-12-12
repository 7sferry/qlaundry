package com.ferry.analytics.core.export.create.promotion;

import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportCreateUseCase{
	void execute(PromotionExportCreateRequest request, AnalyticsAuthPrincipal principal,
	             PromotionExportCreatePresenter presenter);
}

package com.ferry.analytics.core.export.order.create;

import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportCreateUseCase{
	void execute(OrderExportCreateRequest request, AnalyticsAuthPrincipal principal,
	             OrderExportCreatePresenter presenter);
}

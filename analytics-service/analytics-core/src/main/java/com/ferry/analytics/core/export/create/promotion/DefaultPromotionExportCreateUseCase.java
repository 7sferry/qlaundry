package com.ferry.analytics.core.export.create.promotion;

import com.ferry.analytics.core.export.create.ExportCreator;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.PromotionExportFilter;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultPromotionExportCreateUseCase implements PromotionExportCreateUseCase{
	private final ExportCreator creator;

	@Override
	public void execute(PromotionExportCreateRequest request, AnalyticsAuthPrincipal principal,
	                    PromotionExportCreatePresenter presenter){
		request.validate();
		Export export = creator.create(principal, ExportKind.PROMOTION, request.from(), request.to(),
				request.format(), request.delimiter(), new PromotionExportFilter());
		presenter.present(new PromotionExportCreateResponse(export));
	}
}

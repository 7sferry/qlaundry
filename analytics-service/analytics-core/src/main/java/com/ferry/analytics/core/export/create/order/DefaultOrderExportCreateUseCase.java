package com.ferry.analytics.core.export.create.order;

import com.ferry.analytics.core.export.create.ExportCreator;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.OrderExportFilter;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderExportCreateUseCase implements OrderExportCreateUseCase{
	private final ExportCreator creator;

	@Override
	public void execute(OrderExportCreateRequest request, AnalyticsAuthPrincipal principal,
	                    OrderExportCreatePresenter presenter){
		request.validate();
		OrderExportFilter filter = new OrderExportFilter(request.serviceIds());
		Export export = creator.create(principal, ExportKind.ORDER, request.from(), request.to(), request.format(),
				request.delimiter(), filter);
		presenter.present(new OrderExportCreateResponse(export, filter.serviceIds()));
	}
}

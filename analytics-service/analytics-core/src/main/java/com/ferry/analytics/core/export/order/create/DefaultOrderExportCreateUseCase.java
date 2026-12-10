package com.ferry.analytics.core.export.order.create;

import com.ferry.analytics.domain.common.exception.OrderExportConflictException;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderExportCreateUseCase implements OrderExportCreateUseCase{
	private final OrderExportCreateGateway gateway;
	private final IdGenerator idGenerator;
	private final Clock clock;

	@Override
	public void execute(OrderExportCreateRequest request, AnalyticsAuthPrincipal principal,
	                    OrderExportCreatePresenter presenter){
		request.validate();
		OrderExport export = OrderExport.request(idGenerator.generateId(), principal.tenantId(), principal.userId(),
				principal.fullName(), request.from(), request.to(), request.formatOrDefault(),
				request.delimiterOrDefault(), principal.timeZone(), clock.instant());
		if(!gateway.reserve(export)){
			throw new OrderExportConflictException(
					"You already have an order export running. You will be notified when it is done.");
		}
		try{
			gateway.save(export);
			gateway.enqueue(export);
		}catch(RuntimeException e){
			gateway.release(export);
			throw e;
		}
		presenter.present(new OrderExportCreateResponse(export));
	}
}

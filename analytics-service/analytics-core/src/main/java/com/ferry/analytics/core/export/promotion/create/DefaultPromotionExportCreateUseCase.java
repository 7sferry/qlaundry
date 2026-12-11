package com.ferry.analytics.core.export.promotion.create;

import com.ferry.analytics.domain.common.exception.PromotionExportConflictException;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultPromotionExportCreateUseCase implements PromotionExportCreateUseCase{
	private final PromotionExportCreateGateway gateway;
	private final IdGenerator idGenerator;
	private final Clock clock;

	@Override
	public void execute(PromotionExportCreateRequest request, AnalyticsAuthPrincipal principal,
	                    PromotionExportCreatePresenter presenter){
		request.validate();
		PromotionExport export = PromotionExport.request(idGenerator.generateId(), principal.tenantId(),
				principal.userId(), principal.fullName(), request.from(), request.to(), request.formatOrDefault(),
				request.delimiterOrDefault(), principal.timeZone(), clock.instant());
		if(!gateway.reserve(export)){
			throw new PromotionExportConflictException(
					"You already have a promotion export running. You will be notified when it is done.");
		}
		try{
			gateway.save(export);
			gateway.enqueue(export);
		}catch(RuntimeException e){
			gateway.release(export);
			throw e;
		}
		presenter.present(new PromotionExportCreateResponse(export));
	}
}

package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.promotion.create.PromotionExportCreateGateway;
import com.ferry.analytics.domain.export.PromotionExport;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisPromotionExportCreateGateway implements PromotionExportCreateGateway{
	private final PromotionExportJobStore jobStore;

	@Override
	public boolean reserve(PromotionExport export){
		return jobStore.reserve(export);
	}

	@Override
	public void save(PromotionExport export){
		jobStore.save(export);
	}

	@Override
	public void enqueue(PromotionExport export){
		jobStore.enqueue(export);
	}

	@Override
	public void release(PromotionExport export){
		jobStore.release(export);
	}
}

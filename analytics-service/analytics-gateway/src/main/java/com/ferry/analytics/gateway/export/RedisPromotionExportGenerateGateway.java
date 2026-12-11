package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateGateway;
import com.ferry.analytics.domain.export.PromotionExport;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisPromotionExportGenerateGateway implements PromotionExportGenerateGateway{
	private final PromotionExportJobStore jobStore;

	@Override
	public Optional<PromotionExport> find(String exportId){
		return jobStore.find(exportId);
	}

	@Override
	public void save(PromotionExport export){
		jobStore.save(export);
	}

	@Override
	public void release(PromotionExport export){
		jobStore.release(export);
	}
}

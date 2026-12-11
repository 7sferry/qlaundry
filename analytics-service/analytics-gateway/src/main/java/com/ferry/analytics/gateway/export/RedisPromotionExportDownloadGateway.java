package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadGateway;
import com.ferry.analytics.domain.export.PromotionExport;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisPromotionExportDownloadGateway implements PromotionExportDownloadGateway{
	private final PromotionExportJobStore jobStore;

	@Override
	public Optional<PromotionExport> find(String exportId){
		return jobStore.find(exportId);
	}
}

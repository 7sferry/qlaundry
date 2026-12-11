package com.ferry.analytics.core.export.promotion.generate;

import com.ferry.analytics.domain.export.PromotionExport;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportGenerateGateway{
	Optional<PromotionExport> find(String exportId);

	void save(PromotionExport export);

	void release(PromotionExport export);
}

package com.ferry.analytics.core.export.promotion.create;

import com.ferry.analytics.domain.export.PromotionExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportCreateGateway{
	boolean reserve(PromotionExport export);

	void save(PromotionExport export);

	void enqueue(PromotionExport export);

	void release(PromotionExport export);
}

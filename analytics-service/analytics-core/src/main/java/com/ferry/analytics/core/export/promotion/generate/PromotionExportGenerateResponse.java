package com.ferry.analytics.core.export.promotion.generate;

import com.ferry.analytics.domain.export.PromotionExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportGenerateResponse(String exportId, Outcome outcome, PromotionExport export,
                                              String reason){
	public enum Outcome{
		SKIPPED,
		READY,
		FAILED
	}
}

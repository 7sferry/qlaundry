package com.ferry.analytics.domain.export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportFilter() implements ExportFilter{
	@Override
	public ExportKind kind(){
		return ExportKind.PROMOTION;
	}
}

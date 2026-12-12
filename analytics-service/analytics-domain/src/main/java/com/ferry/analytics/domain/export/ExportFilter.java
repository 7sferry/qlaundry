package com.ferry.analytics.domain.export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public sealed interface ExportFilter permits OrderExportFilter, PromotionExportFilter{
	ExportKind kind();

	static ExportFilter none(ExportKind kind){
		return switch(kind){
			case ORDER -> OrderExportFilter.none();
			case PROMOTION -> new PromotionExportFilter();
		};
	}
}

package com.ferry.analytics.core.export.order.generate;

import com.ferry.analytics.domain.export.OrderExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportGenerateResponse(String exportId, Outcome outcome, OrderExport export, String reason){
	public enum Outcome{
		SKIPPED,
		READY,
		FAILED
	}
}

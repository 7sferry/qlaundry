package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.PromotionExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportNotifier{
	void ready(PromotionExport export);

	void failed(PromotionExport export);
}

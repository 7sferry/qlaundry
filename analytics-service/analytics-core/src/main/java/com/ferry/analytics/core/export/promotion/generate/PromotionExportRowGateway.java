package com.ferry.analytics.core.export.promotion.generate;

import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportRow;

import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportRowGateway{
	void streamRows(PromotionExport export, Consumer<PromotionExportRow> consumer);
}

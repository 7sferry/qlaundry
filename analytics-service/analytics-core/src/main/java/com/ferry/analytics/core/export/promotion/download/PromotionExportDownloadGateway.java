package com.ferry.analytics.core.export.promotion.download;

import com.ferry.analytics.domain.export.PromotionExport;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportDownloadGateway{
	Optional<PromotionExport> find(String exportId);
}

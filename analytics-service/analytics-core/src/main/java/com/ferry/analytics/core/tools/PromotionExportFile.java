package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.PromotionExportRow;

import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportFile extends AutoCloseable{
	void append(PromotionExportRow row);

	Path finish();

	@Override
	void close();
}

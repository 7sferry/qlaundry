package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.PromotionExportDownload;

import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportStorage{
	void upload(String objectKey, Path file, String contentType);

	PromotionExportDownload presignDownload(String objectKey, String fileName, String contentType);
}

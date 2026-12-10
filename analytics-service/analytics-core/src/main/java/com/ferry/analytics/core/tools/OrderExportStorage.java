package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.OrderExportDownload;

import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportStorage{
	void upload(String objectKey, Path file, String contentType);

	OrderExportDownload presignDownload(String objectKey, String fileName, String contentType);
}

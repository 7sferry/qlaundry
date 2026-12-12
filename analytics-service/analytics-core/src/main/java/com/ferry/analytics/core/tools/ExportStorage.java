package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDownload;

import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportStorage{
	void upload(Export export, Path file);

	ExportDownload presignDownload(Export export);
}

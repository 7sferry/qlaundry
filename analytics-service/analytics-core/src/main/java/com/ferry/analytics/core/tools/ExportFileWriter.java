package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.Export;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportFileWriter{
	ExportFile open(Export export, List<String> columns);
}

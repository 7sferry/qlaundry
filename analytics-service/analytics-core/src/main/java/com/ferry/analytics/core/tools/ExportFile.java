package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.ExportRow;

import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportFile extends AutoCloseable{
	void append(ExportRow row);

	Path finish();

	@Override
	void close();
}

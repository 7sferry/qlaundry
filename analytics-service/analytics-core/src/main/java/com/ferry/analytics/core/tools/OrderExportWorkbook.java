package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.OrderExportRow;

import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportWorkbook extends AutoCloseable{
	void append(OrderExportRow row);

	Path finish();

	@Override
	void close();
}

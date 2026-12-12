package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportRow;

import java.util.List;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportSource{
	ExportKind kind();

	List<String> columns();

	void streamRows(Export export, Consumer<ExportRow> consumer);
}

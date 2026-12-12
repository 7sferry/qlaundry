package com.ferry.analytics.core.export.generate;

import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportRow;

import java.util.List;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportRowGateway{
	List<String> columns(ExportKind kind);

	void streamRows(Export export, Consumer<ExportRow> consumer);
}

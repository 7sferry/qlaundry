package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.Export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportNotifier{
	void ready(Export export);

	void failed(Export export);
}

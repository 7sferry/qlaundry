package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.OrderExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportNotifier{
	void ready(OrderExport export);

	void failed(OrderExport export);
}

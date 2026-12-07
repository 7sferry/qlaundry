package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.OrderExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportWorkbookWriter{
	OrderExportWorkbook open(OrderExport export);
}

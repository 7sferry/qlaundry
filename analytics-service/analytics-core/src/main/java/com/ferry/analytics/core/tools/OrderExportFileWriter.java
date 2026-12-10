package com.ferry.analytics.core.tools;

import com.ferry.analytics.domain.export.OrderExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportFileWriter{
	OrderExportFile open(OrderExport export);
}

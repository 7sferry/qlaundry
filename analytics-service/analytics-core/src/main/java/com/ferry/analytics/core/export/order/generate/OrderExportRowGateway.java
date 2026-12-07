package com.ferry.analytics.core.export.order.generate;

import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportRow;

import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportRowGateway{
	void streamRows(OrderExport export, int limit, Consumer<OrderExportRow> consumer);
}

package com.ferry.analytics.core.export.order.create;

import com.ferry.analytics.domain.export.OrderExport;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportCreateGateway{
	boolean reserve(OrderExport export);

	void save(OrderExport export);

	void enqueue(OrderExport export);

	void release(OrderExport export);
}

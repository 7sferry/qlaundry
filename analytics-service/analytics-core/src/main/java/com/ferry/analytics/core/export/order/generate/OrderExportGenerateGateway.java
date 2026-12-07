package com.ferry.analytics.core.export.order.generate;

import com.ferry.analytics.domain.export.OrderExport;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportGenerateGateway{
	Optional<OrderExport> find(String exportId);

	void save(OrderExport export);

	void release(OrderExport export);
}

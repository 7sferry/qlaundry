package com.ferry.analytics.core.export.order.download;

import com.ferry.analytics.domain.export.OrderExport;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderExportDownloadGateway{
	Optional<OrderExport> find(String exportId);
}

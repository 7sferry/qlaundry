package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.order.download.OrderExportDownloadGateway;
import com.ferry.analytics.domain.export.OrderExport;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisOrderExportDownloadGateway implements OrderExportDownloadGateway{
	private final OrderExportJobStore jobStore;

	@Override
	public Optional<OrderExport> find(String exportId){
		return jobStore.find(exportId);
	}
}

package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.order.generate.OrderExportGenerateGateway;
import com.ferry.analytics.domain.export.OrderExport;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisOrderExportGenerateGateway implements OrderExportGenerateGateway{
	private final OrderExportJobStore jobStore;

	@Override
	public Optional<OrderExport> find(String exportId){
		return jobStore.find(exportId);
	}

	@Override
	public void save(OrderExport export){
		jobStore.save(export);
	}

	@Override
	public void release(OrderExport export){
		jobStore.release(export);
	}
}

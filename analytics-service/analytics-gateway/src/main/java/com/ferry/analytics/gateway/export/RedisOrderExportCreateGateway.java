package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.order.create.OrderExportCreateGateway;
import com.ferry.analytics.domain.export.OrderExport;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisOrderExportCreateGateway implements OrderExportCreateGateway{
	private final OrderExportJobStore jobStore;

	@Override
	public boolean reserve(OrderExport export){
		return jobStore.reserve(export);
	}

	@Override
	public void save(OrderExport export){
		jobStore.save(export);
	}

	@Override
	public void enqueue(OrderExport export){
		jobStore.enqueue(export);
	}

	@Override
	public void release(OrderExport export){
		jobStore.release(export);
	}
}

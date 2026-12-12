package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.create.ExportCreateGateway;
import com.ferry.analytics.domain.export.Export;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisExportCreateGateway implements ExportCreateGateway{
	private final ExportJobStore jobStore;

	@Override
	public boolean reserve(Export export){
		return jobStore.isReserved(export);
	}

	@Override
	public void save(Export export){
		jobStore.save(export);
	}

	@Override
	public void enqueue(Export export){
		jobStore.enqueue(export);
	}

	@Override
	public void release(Export export){
		jobStore.release(export);
	}
}

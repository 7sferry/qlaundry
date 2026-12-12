package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.generate.ExportGenerateGateway;
import com.ferry.analytics.domain.export.Export;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisExportGenerateGateway implements ExportGenerateGateway{
	private final ExportJobStore jobStore;

	@Override
	public Optional<Export> find(String exportId){
		return jobStore.find(exportId);
	}

	@Override
	public void save(Export export){
		jobStore.save(export);
	}

	@Override
	public void release(Export export){
		jobStore.release(export);
	}
}

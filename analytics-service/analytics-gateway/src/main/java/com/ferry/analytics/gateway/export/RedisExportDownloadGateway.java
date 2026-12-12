package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.download.ExportDownloadGateway;
import com.ferry.analytics.domain.export.Export;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class RedisExportDownloadGateway implements ExportDownloadGateway{
	private final ExportJobStore jobStore;

	@Override
	public Optional<Export> find(String exportId){
		return jobStore.find(exportId);
	}
}

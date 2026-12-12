package com.ferry.analytics.core.export.download;

import com.ferry.analytics.domain.export.Export;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportDownloadGateway{
	Optional<Export> find(String exportId);
}

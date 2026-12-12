package com.ferry.analytics.core.export.generate;

import com.ferry.analytics.domain.export.Export;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportGenerateGateway{
	Optional<Export> find(String exportId);

	void save(Export export);

	void release(Export export);
}

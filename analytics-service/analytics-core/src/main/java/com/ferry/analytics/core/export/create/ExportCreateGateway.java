package com.ferry.analytics.core.export.create;

import com.ferry.analytics.domain.export.Export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface ExportCreateGateway{
	boolean reserve(Export export);

	void save(Export export);

	void enqueue(Export export);

	void release(Export export);
}

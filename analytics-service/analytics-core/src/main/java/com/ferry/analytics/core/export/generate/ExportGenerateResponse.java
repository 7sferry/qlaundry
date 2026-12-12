package com.ferry.analytics.core.export.generate;

import com.ferry.analytics.domain.export.Export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportGenerateResponse(String exportId, Outcome outcome, Export export, String reason){
	public enum Outcome{
		SKIPPED,
		READY,
		FAILED
	}
}

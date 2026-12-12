package com.ferry.analytics.domain.export;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportRow(List<ExportCell> cells){
	public ExportRow{
		cells = cells == null ? List.of() : List.copyOf(cells);
	}

	public static ExportRow of(ExportCell... cells){
		return new ExportRow(List.of(cells));
	}
}

package com.ferry.analytics.domain.export;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@RequiredArgsConstructor
public enum PromotionExportFormat{
	XLSX(".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
	CSV(".csv", "text/csv; charset=UTF-8");

	private final String extension;
	private final String contentType;
}

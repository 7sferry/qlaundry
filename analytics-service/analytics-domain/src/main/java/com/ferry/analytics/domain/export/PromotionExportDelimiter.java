package com.ferry.analytics.domain.export;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@RequiredArgsConstructor
public enum PromotionExportDelimiter{
	COMMA(','),
	TAB('\t');

	private final char character;
}

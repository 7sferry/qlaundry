package com.ferry.analytics.domain.export;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@RequiredArgsConstructor
public enum ExportKind{
	ORDER("order", "an", "orders", "Orders"),
	PROMOTION("promotion", "a", "promotions", "Promotions");

	private final String subject;
	private final String article;
	private final String filePrefix;
	private final String sheetName;

	public String label(){
		return subject + " export";
	}

	public String title(){
		return Character.toUpperCase(subject.charAt(0)) + subject.substring(1) + " export";
	}

	public String withArticle(){
		return article + ' ' + label();
	}
}

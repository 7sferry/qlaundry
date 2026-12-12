package com.ferry.analytics.domain.common.exception;

import com.ferry.analytics.domain.export.ExportKind;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class ExportUnavailableException extends RuntimeException{
	private final ExportKind kind;

	public ExportUnavailableException(ExportKind kind, String message, Throwable cause){
		super(message, cause);
		this.kind = kind;
	}

	public ExportUnavailableException(String message, Throwable cause){
		this(null, message, cause);
	}

	public Optional<ExportKind> kind(){
		return Optional.ofNullable(kind);
	}
}

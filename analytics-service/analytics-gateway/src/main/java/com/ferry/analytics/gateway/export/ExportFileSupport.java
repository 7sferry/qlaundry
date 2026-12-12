package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.export.Export;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

final class ExportFileSupport{
	static final String YES = "Yes";
	static final String NO = "No";

	private ExportFileSupport(){
	}

	static String yesNo(boolean value){
		return value ? YES : NO;
	}

	static Path createTempFile(Export export){
		try{
			return Files.createTempFile(export.kind().getSubject() + "-export-" + export.exportId() + '-',
					export.format().getExtension());
		}catch(IOException e){
			throw new UncheckedIOException("Could not create the " + export.kind().label() + " file", e);
		}
	}

	static void deleteQuietly(Path file){
		if(file == null){
			return;
		}
		try{
			Files.deleteIfExists(file);
		}catch(IOException _){
		}
	}
}

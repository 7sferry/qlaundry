package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.export.PromotionExport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

final class PromotionExportFileSupport{
	static final List<String> HEADERS = List.of("Code", "Name", "Type", "Active", "Combinable", "Usage limit",
			"Starts at", "Ends at", "Redemptions", "Discount given", "Order revenue");
	static final String YES = "Yes";
	static final String NO = "No";

	private PromotionExportFileSupport(){
	}

	static String yesNo(boolean value){
		return value ? YES : NO;
	}

	static Path createTempFile(PromotionExport export){
		try{
			return Files.createTempFile("promotion-export-" + export.exportId() + '-',
					export.format().getExtension());
		}catch(IOException e){
			throw new UncheckedIOException("Could not create the promotion export file", e);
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

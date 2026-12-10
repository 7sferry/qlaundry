package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.export.OrderExport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

final class OrderExportFileSupport{
	static final List<String> HEADERS = List.of("Order number", "Customer", "Service", "Unit", "Unit price",
			"Quantity", "Weight (kg)", "Subtotal", "Discount", "Total", "Promo codes", "Priority", "Status",
			"Created at", "Completed at");
	static final String PROMO_CODE_SEPARATOR = ", ";

	private OrderExportFileSupport(){
	}

	static Path createTempFile(OrderExport export){
		try{
			return Files.createTempFile("order-export-" + export.exportId() + '-', export.format().getExtension());
		}catch(IOException e){
			throw new UncheckedIOException("Could not create the order export file", e);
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

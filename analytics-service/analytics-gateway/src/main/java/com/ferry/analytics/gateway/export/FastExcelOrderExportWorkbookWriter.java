package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.OrderExportWorkbook;
import com.ferry.analytics.core.tools.OrderExportWorkbookWriter;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportRow;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class FastExcelOrderExportWorkbookWriter implements OrderExportWorkbookWriter{
	private static final String APPLICATION = "QLaundry";
	private static final String VERSION = "1.0";
	private static final String SHEET = "Orders";
	private static final int FLUSH_EVERY = 1_000;
	private static final String DATE_TIME_FORMAT = "yyyy-mm-dd hh:mm";
	private static final String MONEY_FORMAT = "#,##0";
	private static final String WEIGHT_FORMAT = "0.00";
	private static final List<String> HEADERS = List.of("Order number", "Customer", "Service", "Unit", "Unit price",
			"Quantity", "Weight (kg)", "Subtotal", "Discount", "Total", "Promo codes", "Priority", "Status",
			"Created at", "Completed at");

	@Override
	public OrderExportWorkbook open(OrderExport export){
		Path file;
		try{
			file = Files.createTempFile("order-export-" + export.exportId() + "-", OrderExport.EXTENSION);
		}catch(IOException e){
			throw new UncheckedIOException("Could not create the order export file", e);
		}
		try{
			return new FastExcelOrderExportWorkbook(file, export.timeZone());
		}catch(IOException e){
			deleteQuietly(file);
			throw new UncheckedIOException("Could not create the order export file", e);
		}catch(RuntimeException e){
			deleteQuietly(file);
			throw e;
		}
	}

	private static void deleteQuietly(Path file){
		if(file == null){
			return;
		}
		try{
			Files.deleteIfExists(file);
		}catch(IOException _){
		}
	}

	private static final class FastExcelOrderExportWorkbook implements OrderExportWorkbook{
		private final Path file;
		private final ZoneId zone;
		private final OutputStream output;
		private final Workbook workbook;
		private final Worksheet sheet;
		private int row;
		private boolean finished;

		private FastExcelOrderExportWorkbook(Path file, ZoneId zone) throws IOException{
			this.file = file;
			this.zone = zone;
			this.output = new BufferedOutputStream(Files.newOutputStream(file));
			this.workbook = new Workbook(output, APPLICATION, VERSION);
			this.sheet = workbook.newWorksheet(SHEET);
			for(int column = 0; column < HEADERS.size(); column++){
				sheet.value(0, column, HEADERS.get(column));
				sheet.style(0, column).bold().set();
			}
			sheet.freezePane(0, 1);
			row = 1;
		}

		@Override
		public void append(OrderExportRow order){
			sheet.value(row, 0, order.orderNumber());
			text(1, order.customerName());
			sheet.value(row, 2, order.serviceName());
			sheet.value(row, 3, order.unit());
			money(4, order.unitPrice());
			sheet.value(row, 5, order.quantity());
			if(order.weightKg() != null){
				sheet.value(row, 6, order.weightKg());
				sheet.style(row, 6).format(WEIGHT_FORMAT).set();
			}
			money(7, order.subtotal());
			money(8, order.discount());
			money(9, order.totalPrice());
			text(10, order.promoCodes().isEmpty() ? null : String.join(", ", order.promoCodes()));
			sheet.value(row, 11, order.priority());
			sheet.value(row, 12, order.status());
			dateTime(13, order.createdAt());
			dateTime(14, order.completedAt());
			row++;
			if(row % FLUSH_EVERY == 0){
				flush();
			}
		}

		@Override
		public Path finish(){
			try{
				workbook.finish();
				output.close();
				finished = true;
				return file;
			}catch(IOException e){
				throw new UncheckedIOException("Could not finish the order export file", e);
			}
		}

		@Override
		public void close(){
			if(!finished){
				try{
					output.close();
				}catch(IOException _){
				}
			}
			deleteQuietly(file);
		}

		private void text(int column, String value){
			if(value != null && !value.isBlank()){
				sheet.value(row, column, value);
			}
		}

		private void money(int column, BigDecimal value){
			if(value != null){
				sheet.value(row, column, value);
				sheet.style(row, column).format(MONEY_FORMAT).set();
			}
		}

		private void dateTime(int column, Instant value){
			if(value != null){
				sheet.value(row, column, LocalDateTime.ofInstant(value, zone));
				sheet.style(row, column).format(DATE_TIME_FORMAT).set();
			}
		}

		private void flush(){
			try{
				sheet.flush();
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the order export file", e);
			}
		}
	}
}

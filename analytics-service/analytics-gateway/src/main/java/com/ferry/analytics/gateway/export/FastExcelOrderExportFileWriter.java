package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.OrderExportFile;
import com.ferry.analytics.core.tools.OrderExportFileWriter;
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

import static com.ferry.analytics.gateway.export.OrderExportFileSupport.HEADERS;
import static com.ferry.analytics.gateway.export.OrderExportFileSupport.PROMO_CODE_SEPARATOR;
import static com.ferry.analytics.gateway.export.OrderExportFileSupport.createTempFile;
import static com.ferry.analytics.gateway.export.OrderExportFileSupport.deleteQuietly;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class FastExcelOrderExportFileWriter implements OrderExportFileWriter{
	private static final String APPLICATION = "QLaundry";
	private static final String VERSION = "1.0";
	private static final String SHEET = "Orders";
	private static final int FLUSH_EVERY = 1_000;
	private static final String DATE_TIME_FORMAT = "yyyy-mm-dd hh:mm";
	private static final String MONEY_FORMAT = "#,##0";
	private static final String WEIGHT_FORMAT = "0.00";

	@Override
	public OrderExportFile open(OrderExport export){
		Path file = createTempFile(export);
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

	private static final class FastExcelOrderExportWorkbook implements OrderExportFile{
		private final Path file;
		private final ZoneId zone;
		private final OutputStream output;
		private final Workbook workbook;
		private Worksheet sheet;
		private int sheets;
		private int row;
		private boolean finished;

		private FastExcelOrderExportWorkbook(Path file, ZoneId zone) throws IOException{
			this.file = file;
			this.zone = zone;
			this.output = new BufferedOutputStream(Files.newOutputStream(file));
			this.workbook = new Workbook(output, APPLICATION, VERSION);
			newSheet();
		}

		@Override
		public void append(OrderExportRow row){
			if(this.row >= Worksheet.MAX_ROWS){
				finishSheet();
				newSheet();
			}
			sheet.value(this.row, 0, row.orderNumber());
			text(1, row.customerName());
			sheet.value(this.row, 2, row.serviceName());
			sheet.value(this.row, 3, row.unit());
			money(4, row.unitPrice());
			sheet.value(this.row, 5, row.quantity());
			if(row.weightKg() != null){
				sheet.value(this.row, 6, row.weightKg());
				sheet.style(this.row, 6).format(WEIGHT_FORMAT).set();
			}
			money(7, row.subtotal());
			money(8, row.discount());
			money(9, row.totalPrice());
			text(10, row.promoCodes().isEmpty() ? null : String.join(PROMO_CODE_SEPARATOR, row.promoCodes()));
			sheet.value(this.row, 11, row.priority());
			sheet.value(this.row, 12, row.status());
			dateTime(13, row.createdAt());
			dateTime(14, row.completedAt());
			this.row++;
			if(this.row % FLUSH_EVERY == 0){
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

		private void newSheet(){
			sheets++;
			sheet = workbook.newWorksheet(sheets == 1 ? SHEET : SHEET + ' ' + sheets);
			for(int column = 0; column < HEADERS.size(); column++){
				sheet.value(0, column, HEADERS.get(column));
				sheet.style(0, column).bold().set();
			}
			sheet.freezePane(0, 1);
			row = 1;
		}

		private void finishSheet(){
			try{
				sheet.finish();
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the order export file", e);
			}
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

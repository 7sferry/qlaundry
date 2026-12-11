package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.PromotionExportFile;
import com.ferry.analytics.core.tools.PromotionExportFileWriter;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportRow;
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

import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.HEADERS;
import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.createTempFile;
import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.deleteQuietly;
import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.yesNo;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class FastExcelPromotionExportFileWriter implements PromotionExportFileWriter{
	private static final String APPLICATION = "QLaundry";
	private static final String VERSION = "1.0";
	private static final String SHEET = "Promotions";
	private static final int FLUSH_EVERY = 1_000;
	private static final String DATE_TIME_FORMAT = "yyyy-mm-dd hh:mm";
	private static final String MONEY_FORMAT = "#,##0";

	@Override
	public PromotionExportFile open(PromotionExport export){
		Path file = createTempFile(export);
		try{
			return new FastExcelPromotionExportWorkbook(file, export.timeZone());
		}catch(IOException e){
			deleteQuietly(file);
			throw new UncheckedIOException("Could not create the promotion export file", e);
		}catch(RuntimeException e){
			deleteQuietly(file);
			throw e;
		}
	}

	private static final class FastExcelPromotionExportWorkbook implements PromotionExportFile{
		private final Path file;
		private final ZoneId zone;
		private final OutputStream output;
		private final Workbook workbook;
		private final Worksheet sheet;
		private int row;
		private boolean finished;

		private FastExcelPromotionExportWorkbook(Path file, ZoneId zone) throws IOException{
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
			this.row = 1;
		}

		@Override
		public void append(PromotionExportRow row){
			sheet.value(this.row, 0, row.code());
			sheet.value(this.row, 1, row.name());
			sheet.value(this.row, 2, row.type());
			sheet.value(this.row, 3, yesNo(row.active()));
			sheet.value(this.row, 4, yesNo(row.combinable()));
			if(row.usageLimit() != null){
				sheet.value(this.row, 5, row.usageLimit());
			}
			dateTime(6, row.startAt());
			dateTime(7, row.endAt());
			sheet.value(this.row, 8, row.redemptions());
			money(9, row.discount());
			money(10, row.revenue());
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
				throw new UncheckedIOException("Could not finish the promotion export file", e);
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

		private void money(int column, BigDecimal value){
			sheet.value(row, column, value);
			sheet.style(row, column).format(MONEY_FORMAT).set();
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
				throw new UncheckedIOException("Could not write the promotion export file", e);
			}
		}
	}
}

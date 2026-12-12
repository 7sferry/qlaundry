package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.ExportFile;
import com.ferry.analytics.core.tools.ExportFileWriter;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportCell;
import com.ferry.analytics.domain.export.ExportRow;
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

import static com.ferry.analytics.gateway.export.ExportFileSupport.createTempFile;
import static com.ferry.analytics.gateway.export.ExportFileSupport.deleteQuietly;
import static com.ferry.analytics.gateway.export.ExportFileSupport.yesNo;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class FastExcelExportFileWriter implements ExportFileWriter{
	private static final String APPLICATION = "QLaundry";
	private static final String VERSION = "1.0";
	private static final int FLUSH_EVERY = 1_000;
	private static final String DATE_TIME_FORMAT = "yyyy-mm-dd hh:mm";
	private static final String MONEY_FORMAT = "#,##0";

	@Override
	public ExportFile open(Export export, List<String> columns){
		Path file = createTempFile(export);
		try{
			return new FastExcelExportWorkbook(file, export, columns);
		}catch(IOException e){
			deleteQuietly(file);
			throw new UncheckedIOException("Could not create the " + export.kind().label() + " file", e);
		}catch(RuntimeException e){
			deleteQuietly(file);
			throw e;
		}
	}

	private static String decimalFormat(int scale){
		return scale <= 0 ? "0" : "0." + "0".repeat(scale);
	}

	private static final class FastExcelExportWorkbook implements ExportFile{
		private final Path file;
		private final ZoneId zone;
		private final String sheetName;
		private final String label;
		private final List<String> columns;
		private final OutputStream output;
		private final Workbook workbook;
		private Worksheet sheet;
		private int sheets;
		private int row;
		private boolean finished;

		private FastExcelExportWorkbook(Path file, Export export, List<String> columns) throws IOException{
			this.file = file;
			this.zone = export.timeZone();
			this.sheetName = export.kind().getSheetName();
			this.label = export.kind().label();
			this.columns = List.copyOf(columns);
			this.output = new BufferedOutputStream(Files.newOutputStream(file));
			this.workbook = new Workbook(output, APPLICATION, VERSION);
			newSheet();
		}

		@Override
		public void append(ExportRow row){
			if(this.row >= Worksheet.MAX_ROWS){
				finishSheet();
				newSheet();
			}
			List<ExportCell> cells = row.cells();
			for(int column = 0; column < cells.size(); column++){
				cell(column, cells.get(column));
			}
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
				throw new UncheckedIOException("Could not finish the " + label + " file", e);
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
			sheet = workbook.newWorksheet(sheets == 1 ? sheetName : sheetName + ' ' + sheets);
			for(int column = 0; column < columns.size(); column++){
				sheet.value(0, column, columns.get(column));
				sheet.style(0, column).bold().set();
			}
			sheet.freezePane(0, 1);
			row = 1;
		}

		private void finishSheet(){
			try{
				sheet.finish();
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the " + label + " file", e);
			}
		}

		private void cell(int column, ExportCell cell){
			switch(cell){
				case ExportCell.Text(String value) -> sheet.value(row, column, value);
				case ExportCell.WholeNumber(long value) -> sheet.value(row, column, value);
				case ExportCell.Decimal(double value, int scale) -> {
					sheet.value(row, column, value);
					sheet.style(row, column).format(decimalFormat(scale)).set();
				}
				case ExportCell.Money(BigDecimal value) -> {
					sheet.value(row, column, value);
					sheet.style(row, column).format(MONEY_FORMAT).set();
				}
				case ExportCell.DateTime(Instant value) -> {
					sheet.value(row, column, LocalDateTime.ofInstant(value, zone));
					sheet.style(row, column).format(DATE_TIME_FORMAT).set();
				}
				case ExportCell.YesNo(boolean value) -> sheet.value(row, column, yesNo(value));
				case ExportCell.Empty() -> {
				}
			}
		}

		private void flush(){
			try{
				sheet.flush();
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the " + label + " file", e);
			}
		}
	}
}

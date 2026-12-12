package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.ExportFile;
import com.ferry.analytics.core.tools.ExportFileWriter;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportCell;
import com.ferry.analytics.domain.export.ExportRow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.ferry.analytics.gateway.export.ExportFileSupport.createTempFile;
import static com.ferry.analytics.gateway.export.ExportFileSupport.deleteQuietly;
import static com.ferry.analytics.gateway.export.ExportFileSupport.yesNo;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class CsvExportFileWriter implements ExportFileWriter{
	private static final char BYTE_ORDER_MARK = '﻿';
	private static final char QUOTE = '"';
	private static final String ESCAPED_QUOTE = "\"\"";
	private static final String LINE_END = "\r\n";
	private static final String FORMULA_GUARD = "'";
	private static final String FORMULA_PREFIXES = "=+-@\t\r";
	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	@Override
	public ExportFile open(Export export, List<String> columns){
		Path file = createTempFile(export);
		try{
			return new CsvExportFile(file, export, columns);
		}catch(IOException e){
			deleteQuietly(file);
			throw new UncheckedIOException("Could not create the " + export.kind().label() + " file", e);
		}catch(RuntimeException e){
			deleteQuietly(file);
			throw e;
		}
	}

	private static final class CsvExportFile implements ExportFile{
		private final Path file;
		private final ZoneId zone;
		private final char delimiter;
		private final String label;
		private final Writer output;
		private boolean finished;

		private CsvExportFile(Path file, Export export, List<String> columns) throws IOException{
			this.file = file;
			this.zone = export.timeZone();
			this.delimiter = export.delimiter().getCharacter();
			this.label = export.kind().label();
			this.output = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
			output.write(BYTE_ORDER_MARK);
			for(int column = 0; column < columns.size(); column++){
				write(column, columns.get(column));
			}
			output.write(LINE_END);
		}

		@Override
		public void append(ExportRow row){
			try{
				List<ExportCell> cells = row.cells();
				for(int column = 0; column < cells.size(); column++){
					write(column, value(cells.get(column)));
				}
				output.write(LINE_END);
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the " + label + " file", e);
			}
		}

		@Override
		public Path finish(){
			try{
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

		private void write(int column, String value) throws IOException{
			if(column > 0){
				output.write(delimiter);
			}
			output.write(QUOTE);
			output.write(value.replace(String.valueOf(QUOTE), ESCAPED_QUOTE));
			output.write(QUOTE);
		}

		private String value(ExportCell cell){
			return switch(cell){
				case ExportCell.Text(String value) -> text(value);
				case ExportCell.WholeNumber(long value) -> String.valueOf(value);
				case ExportCell.Decimal(double value, int _) -> BigDecimal.valueOf(value).toPlainString();
				case ExportCell.Money(BigDecimal value) -> value.toPlainString();
				case ExportCell.DateTime(Instant value) -> DATE_TIME_FORMAT.format(value.atZone(zone));
				case ExportCell.YesNo(boolean value) -> yesNo(value);
				case ExportCell.Empty() -> "";
			};
		}

		private static String text(String value){
			if(value == null || value.isEmpty()){
				return "";
			}
			return FORMULA_PREFIXES.indexOf(value.charAt(0)) >= 0 ? FORMULA_GUARD + value : value;
		}
	}
}

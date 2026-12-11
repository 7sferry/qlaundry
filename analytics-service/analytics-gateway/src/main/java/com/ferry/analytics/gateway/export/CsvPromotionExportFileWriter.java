package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.PromotionExportFile;
import com.ferry.analytics.core.tools.PromotionExportFileWriter;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportRow;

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

import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.HEADERS;
import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.createTempFile;
import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.deleteQuietly;
import static com.ferry.analytics.gateway.export.PromotionExportFileSupport.yesNo;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class CsvPromotionExportFileWriter implements PromotionExportFileWriter{
	private static final char BYTE_ORDER_MARK = '\uFEFF';
	private static final char QUOTE = '"';
	private static final String ESCAPED_QUOTE = "\"\"";
	private static final String LINE_END = "\r\n";
	private static final String FORMULA_GUARD = "'";
	private static final String FORMULA_PREFIXES = "=+-@\t\r";
	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	@Override
	public PromotionExportFile open(PromotionExport export){
		Path file = createTempFile(export);
		try{
			return new CsvPromotionExportFile(file, export.timeZone(), export.delimiter().getCharacter());
		}catch(IOException e){
			deleteQuietly(file);
			throw new UncheckedIOException("Could not create the promotion export file", e);
		}catch(RuntimeException e){
			deleteQuietly(file);
			throw e;
		}
	}

	private static final class CsvPromotionExportFile implements PromotionExportFile{
		private final Path file;
		private final ZoneId zone;
		private final char delimiter;
		private final Writer output;
		private boolean finished;

		private CsvPromotionExportFile(Path file, ZoneId zone, char delimiter) throws IOException{
			this.file = file;
			this.zone = zone;
			this.delimiter = delimiter;
			this.output = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
			output.write(BYTE_ORDER_MARK);
			for(int column = 0; column < HEADERS.size(); column++){
				cell(column, HEADERS.get(column));
			}
			output.write(LINE_END);
		}

		@Override
		public void append(PromotionExportRow row){
			try{
				cell(0, text(row.code()));
				cell(1, text(row.name()));
				cell(2, text(row.type()));
				cell(3, yesNo(row.active()));
				cell(4, yesNo(row.combinable()));
				cell(5, row.usageLimit() == null ? "" : String.valueOf(row.usageLimit()));
				cell(6, dateTime(row.startAt()));
				cell(7, dateTime(row.endAt()));
				cell(8, String.valueOf(row.redemptions()));
				cell(9, number(row.discount()));
				cell(10, number(row.revenue()));
				output.write(LINE_END);
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the promotion export file", e);
			}
		}

		@Override
		public Path finish(){
			try{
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

		private void cell(int column, String value) throws IOException{
			if(column > 0){
				output.write(delimiter);
			}
			output.write(QUOTE);
			output.write(value.replace(String.valueOf(QUOTE), ESCAPED_QUOTE));
			output.write(QUOTE);
		}

		private static String text(String value){
			if(value == null || value.isEmpty()){
				return "";
			}
			return FORMULA_PREFIXES.indexOf(value.charAt(0)) >= 0 ? FORMULA_GUARD + value : value;
		}

		private static String number(BigDecimal value){
			return value == null ? "" : value.toPlainString();
		}

		private String dateTime(Instant value){
			return value == null ? "" : DATE_TIME_FORMAT.format(value.atZone(zone));
		}
	}
}

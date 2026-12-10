package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.OrderExportFile;
import com.ferry.analytics.core.tools.OrderExportFileWriter;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportRow;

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

import static com.ferry.analytics.gateway.export.OrderExportFileSupport.HEADERS;
import static com.ferry.analytics.gateway.export.OrderExportFileSupport.PROMO_CODE_SEPARATOR;
import static com.ferry.analytics.gateway.export.OrderExportFileSupport.createTempFile;
import static com.ferry.analytics.gateway.export.OrderExportFileSupport.deleteQuietly;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class CsvOrderExportFileWriter implements OrderExportFileWriter{
	private static final char BYTE_ORDER_MARK = '\uFEFF';
	private static final char QUOTE = '"';
	private static final String ESCAPED_QUOTE = "\"\"";
	private static final String LINE_END = "\r\n";
	private static final String FORMULA_GUARD = "'";
	private static final String FORMULA_PREFIXES = "=+-@\t\r";
	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	@Override
	public OrderExportFile open(OrderExport export){
		Path file = createTempFile(export);
		try{
			return new CsvOrderExportFile(file, export.timeZone(), export.delimiter().getCharacter());
		}catch(IOException e){
			deleteQuietly(file);
			throw new UncheckedIOException("Could not create the order export file", e);
		}catch(RuntimeException e){
			deleteQuietly(file);
			throw e;
		}
	}

	private static final class CsvOrderExportFile implements OrderExportFile{
		private final Path file;
		private final ZoneId zone;
		private final char delimiter;
		private final Writer output;
		private boolean finished;

		private CsvOrderExportFile(Path file, ZoneId zone, char delimiter) throws IOException{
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
		public void append(OrderExportRow row){
			try{
				cell(0, text(row.orderNumber()));
				cell(1, text(row.customerName()));
				cell(2, text(row.serviceName()));
				cell(3, text(row.unit()));
				cell(4, number(row.unitPrice()));
				cell(5, String.valueOf(row.quantity()));
				cell(6, row.weightKg() == null ? "" : BigDecimal.valueOf(row.weightKg()).toPlainString());
				cell(7, number(row.subtotal()));
				cell(8, number(row.discount()));
				cell(9, number(row.totalPrice()));
				cell(10, text(String.join(PROMO_CODE_SEPARATOR, row.promoCodes())));
				cell(11, text(row.priority()));
				cell(12, text(row.status()));
				cell(13, dateTime(row.createdAt()));
				cell(14, dateTime(row.completedAt()));
				output.write(LINE_END);
			}catch(IOException e){
				throw new UncheckedIOException("Could not write the order export file", e);
			}
		}

		@Override
		public Path finish(){
			try{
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

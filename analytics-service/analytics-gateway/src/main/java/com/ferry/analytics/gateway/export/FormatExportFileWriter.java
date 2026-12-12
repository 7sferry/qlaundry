package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.ExportFile;
import com.ferry.analytics.core.tools.ExportFileWriter;
import com.ferry.analytics.domain.export.Export;
import lombok.RequiredArgsConstructor;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class FormatExportFileWriter implements ExportFileWriter{
	private final ExportFileWriter xlsxWriter;
	private final ExportFileWriter csvWriter;

	@Override
	public ExportFile open(Export export, List<String> columns){
		return switch(export.format()){
			case XLSX -> xlsxWriter.open(export, columns);
			case CSV -> csvWriter.open(export, columns);
		};
	}
}

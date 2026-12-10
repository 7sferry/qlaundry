package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.OrderExportFile;
import com.ferry.analytics.core.tools.OrderExportFileWriter;
import com.ferry.analytics.domain.export.OrderExport;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class FormatOrderExportFileWriter implements OrderExportFileWriter{
	private final OrderExportFileWriter xlsxWriter;
	private final OrderExportFileWriter csvWriter;

	@Override
	public OrderExportFile open(OrderExport export){
		return switch(export.format()){
			case XLSX -> xlsxWriter.open(export);
			case CSV -> csvWriter.open(export);
		};
	}
}

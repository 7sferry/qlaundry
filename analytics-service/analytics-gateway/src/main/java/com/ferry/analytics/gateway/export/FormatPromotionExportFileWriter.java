package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.PromotionExportFile;
import com.ferry.analytics.core.tools.PromotionExportFileWriter;
import com.ferry.analytics.domain.export.PromotionExport;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class FormatPromotionExportFileWriter implements PromotionExportFileWriter{
	private final PromotionExportFileWriter xlsxWriter;
	private final PromotionExportFileWriter csvWriter;

	@Override
	public PromotionExportFile open(PromotionExport export){
		return switch(export.format()){
			case XLSX -> xlsxWriter.open(export);
			case CSV -> csvWriter.open(export);
		};
	}
}

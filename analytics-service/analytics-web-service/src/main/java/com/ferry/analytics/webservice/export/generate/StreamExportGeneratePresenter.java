package com.ferry.analytics.webservice.export.generate;

import com.ferry.analytics.core.export.generate.ExportGeneratePresenter;
import com.ferry.analytics.core.export.generate.ExportGenerateResponse;
import lombok.Getter;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamExportGeneratePresenter implements ExportGeneratePresenter{
	private ExportGenerateResponse response;

	@Override
	public void present(ExportGenerateResponse response){
		this.response = response;
	}
}

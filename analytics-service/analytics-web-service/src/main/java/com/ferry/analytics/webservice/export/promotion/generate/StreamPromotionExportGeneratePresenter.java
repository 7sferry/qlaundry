package com.ferry.analytics.webservice.export.promotion.generate;

import com.ferry.analytics.core.export.promotion.generate.PromotionExportGeneratePresenter;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateResponse;
import lombok.Getter;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamPromotionExportGeneratePresenter implements PromotionExportGeneratePresenter{
	private PromotionExportGenerateResponse response;

	@Override
	public void present(PromotionExportGenerateResponse response){
		this.response = response;
	}
}

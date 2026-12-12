package com.ferry.analytics.webservice.export.create.promotion;

import com.ferry.analytics.core.export.create.promotion.PromotionExportCreatePresenter;
import com.ferry.analytics.core.export.create.promotion.PromotionExportCreateResponse;
import com.ferry.analytics.domain.export.Export;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebPromotionExportCreatePresenter implements PromotionExportCreatePresenter{
	private ResponseEntity<PromotionExportCreateRestResponse> responseEntity;

	@Override
	public void present(PromotionExportCreateResponse response){
		Export export = response.export();
		responseEntity = ResponseEntity.status(HttpStatus.ACCEPTED)
				.body(new PromotionExportCreateRestResponse(export.exportId(), export.status().name(),
						export.from().toString(), export.to().toString(), export.format().name(),
						export.delimiter().name(), export.expiresAt().toEpochMilli()));
	}
}

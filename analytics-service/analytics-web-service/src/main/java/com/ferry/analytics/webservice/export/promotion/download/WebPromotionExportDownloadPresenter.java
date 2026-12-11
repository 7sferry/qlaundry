package com.ferry.analytics.webservice.export.promotion.download;

import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadPresenter;
import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebPromotionExportDownloadPresenter implements PromotionExportDownloadPresenter{
	private ResponseEntity<PromotionExportDownloadRestResponse> responseEntity;

	@Override
	public void present(PromotionExportDownloadResponse response){
		responseEntity = ResponseEntity.ok(new PromotionExportDownloadRestResponse(response.download().url(),
				response.download().expiresAt().toEpochMilli(), response.export().fileName(),
				response.export().rowCount()));
	}
}

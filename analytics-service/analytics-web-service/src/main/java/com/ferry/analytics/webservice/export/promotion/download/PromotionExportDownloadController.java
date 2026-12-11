package com.ferry.analytics.webservice.export.promotion.download;

import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadRequest;
import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadUseCase;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class PromotionExportDownloadController{
	private final PromotionExportDownloadUseCase promotionExportDownloadUseCase;

	@GetMapping("/analytics/export/promotion/download")
	public ResponseEntity<?> downloadPromotionExport(PromotionExportDownloadRequest request,
	                                                 @AuthenticationPrincipal AnalyticsAuthPrincipal principal){
		WebPromotionExportDownloadPresenter presenter = new WebPromotionExportDownloadPresenter();
		promotionExportDownloadUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}
}

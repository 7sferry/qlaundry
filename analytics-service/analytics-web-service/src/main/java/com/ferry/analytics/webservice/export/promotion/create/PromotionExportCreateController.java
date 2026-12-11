package com.ferry.analytics.webservice.export.promotion.create;

import com.ferry.analytics.core.export.promotion.create.PromotionExportCreateRequest;
import com.ferry.analytics.core.export.promotion.create.PromotionExportCreateUseCase;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class PromotionExportCreateController{
	private final PromotionExportCreateUseCase promotionExportCreateUseCase;

	@PostMapping("/analytics/export/promotion")
	public ResponseEntity<?> createPromotionExport(@RequestBody PromotionExportCreateRequest request,
	                                               @AuthenticationPrincipal AnalyticsAuthPrincipal principal){
		WebPromotionExportCreatePresenter presenter = new WebPromotionExportCreatePresenter();
		promotionExportCreateUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}
}

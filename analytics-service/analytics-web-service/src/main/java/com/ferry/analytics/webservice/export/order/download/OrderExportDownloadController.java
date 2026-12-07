package com.ferry.analytics.webservice.export.order.download;

import com.ferry.analytics.core.export.order.download.OrderExportDownloadRequest;
import com.ferry.analytics.core.export.order.download.OrderExportDownloadUseCase;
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
public class OrderExportDownloadController{
	private final OrderExportDownloadUseCase orderExportDownloadUseCase;

	@GetMapping("/analytics/export/order/download")
	public ResponseEntity<?> downloadOrderExport(OrderExportDownloadRequest request,
	                                             @AuthenticationPrincipal AnalyticsAuthPrincipal principal){
		WebOrderExportDownloadPresenter presenter = new WebOrderExportDownloadPresenter();
		orderExportDownloadUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}
}

package com.ferry.analytics.webservice.export.create.order;

import com.ferry.analytics.core.export.create.order.OrderExportCreateRequest;
import com.ferry.analytics.core.export.create.order.OrderExportCreateUseCase;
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
public class OrderExportCreateController{
	private final OrderExportCreateUseCase orderExportCreateUseCase;

	@PostMapping("/analytics/export/order")
	public ResponseEntity<?> createOrderExport(@RequestBody OrderExportCreateRequest request,
	                                           @AuthenticationPrincipal AnalyticsAuthPrincipal principal){
		WebOrderExportCreatePresenter presenter = new WebOrderExportCreatePresenter();
		orderExportCreateUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}
}

package com.ferry.analytics.webservice.export.create.order;

import com.ferry.analytics.core.export.create.order.OrderExportCreatePresenter;
import com.ferry.analytics.core.export.create.order.OrderExportCreateResponse;
import com.ferry.analytics.domain.export.Export;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebOrderExportCreatePresenter implements OrderExportCreatePresenter{
	private ResponseEntity<OrderExportCreateRestResponse> responseEntity;

	@Override
	public void present(OrderExportCreateResponse response){
		Export export = response.export();
		responseEntity = ResponseEntity.status(HttpStatus.ACCEPTED)
				.body(new OrderExportCreateRestResponse(export.exportId(), export.status().name(),
						export.from().toString(), export.to().toString(), export.format().name(),
						export.delimiter().name(), response.serviceIds(), export.expiresAt().toEpochMilli()));
	}
}

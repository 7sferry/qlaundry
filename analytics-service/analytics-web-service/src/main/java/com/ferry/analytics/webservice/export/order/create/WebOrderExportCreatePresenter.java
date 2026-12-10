package com.ferry.analytics.webservice.export.order.create;

import com.ferry.analytics.core.export.order.create.OrderExportCreatePresenter;
import com.ferry.analytics.core.export.order.create.OrderExportCreateResponse;
import com.ferry.analytics.domain.export.OrderExport;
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
		OrderExport export = response.export();
		responseEntity = ResponseEntity.status(HttpStatus.ACCEPTED)
				.body(new OrderExportCreateRestResponse(export.exportId(), export.status().name(),
						export.from().toString(), export.to().toString(), export.format().name(),
						export.delimiter().name(), export.expiresAt().toEpochMilli()));
	}
}

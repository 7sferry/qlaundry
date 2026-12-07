package com.ferry.analytics.webservice.export.order.download;

import com.ferry.analytics.core.export.order.download.OrderExportDownloadPresenter;
import com.ferry.analytics.core.export.order.download.OrderExportDownloadResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebOrderExportDownloadPresenter implements OrderExportDownloadPresenter{
	private ResponseEntity<OrderExportDownloadRestResponse> responseEntity;

	@Override
	public void present(OrderExportDownloadResponse response){
		responseEntity = ResponseEntity.ok(new OrderExportDownloadRestResponse(response.download().url(),
				response.download().expiresAt().toEpochMilli(), response.export().fileName(),
				response.export().rowCount(), response.export().truncated()));
	}
}

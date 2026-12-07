package com.ferry.analytics.webservice.export.order.generate;

import com.ferry.analytics.core.export.order.generate.OrderExportGeneratePresenter;
import com.ferry.analytics.core.export.order.generate.OrderExportGenerateResponse;
import lombok.Getter;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamOrderExportGeneratePresenter implements OrderExportGeneratePresenter{
	private OrderExportGenerateResponse response;

	@Override
	public void present(OrderExportGenerateResponse response){
		this.response = response;
	}
}

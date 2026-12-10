package com.ferry.analytics.core.export.order.download;

import com.ferry.analytics.core.tools.OrderExportStorage;
import com.ferry.analytics.domain.common.exception.OrderExportConflictException;
import com.ferry.analytics.domain.common.exception.OrderExportNotFoundException;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportDownload;
import com.ferry.analytics.domain.export.OrderExportStatus;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderExportDownloadUseCase implements OrderExportDownloadUseCase{
	private final OrderExportDownloadGateway gateway;
	private final OrderExportStorage storage;
	private final Clock clock;

	@Override
	public void execute(OrderExportDownloadRequest request, AnalyticsAuthPrincipal principal,
	                    OrderExportDownloadPresenter presenter){
		request.validate();
		OrderExport export = gateway.find(request.exportId())
				.filter(found -> found.ownedBy(principal.tenantId(), principal.userId()))
				.filter(found -> !found.expired(clock.instant()))
				.orElseThrow(() -> new OrderExportNotFoundException("Order export not found or expired"));
		if(export.status() == OrderExportStatus.FAILED){
			throw new OrderExportConflictException("This order export failed. Start a new one.");
		}
		if(export.status() != OrderExportStatus.READY){
			throw new OrderExportConflictException("This order export is not ready yet.");
		}
		OrderExportDownload download = storage.presignDownload(export.objectKey(), export.fileName(),
				export.format().getContentType());
		presenter.present(new OrderExportDownloadResponse(export, download));
	}
}

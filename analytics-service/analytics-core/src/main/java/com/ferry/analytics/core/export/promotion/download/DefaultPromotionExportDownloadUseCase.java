package com.ferry.analytics.core.export.promotion.download;

import com.ferry.analytics.core.tools.PromotionExportStorage;
import com.ferry.analytics.domain.common.exception.PromotionExportConflictException;
import com.ferry.analytics.domain.common.exception.PromotionExportNotFoundException;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportDownload;
import com.ferry.analytics.domain.export.PromotionExportStatus;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultPromotionExportDownloadUseCase implements PromotionExportDownloadUseCase{
	private final PromotionExportDownloadGateway gateway;
	private final PromotionExportStorage storage;
	private final Clock clock;

	@Override
	public void execute(PromotionExportDownloadRequest request, AnalyticsAuthPrincipal principal,
	                    PromotionExportDownloadPresenter presenter){
		request.validate();
		PromotionExport export = gateway.find(request.exportId())
				.filter(found -> found.ownedBy(principal.tenantId(), principal.userId()))
				.filter(found -> !found.expired(clock.instant()))
				.orElseThrow(() -> new PromotionExportNotFoundException("Promotion export not found or expired"));
		if(export.status() == PromotionExportStatus.FAILED){
			throw new PromotionExportConflictException("This promotion export failed. Start a new one.");
		}
		if(export.status() != PromotionExportStatus.READY){
			throw new PromotionExportConflictException("This promotion export is not ready yet.");
		}
		PromotionExportDownload download = storage.presignDownload(export.objectKey(), export.fileName(),
				export.format().getContentType());
		presenter.present(new PromotionExportDownloadResponse(export, download));
	}
}

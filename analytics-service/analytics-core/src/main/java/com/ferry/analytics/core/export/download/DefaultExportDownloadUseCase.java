package com.ferry.analytics.core.export.download;

import com.ferry.analytics.core.tools.ExportStorage;
import com.ferry.analytics.domain.common.exception.ExportConflictException;
import com.ferry.analytics.domain.common.exception.ExportNotFoundException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDownload;
import com.ferry.analytics.domain.export.ExportStatus;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultExportDownloadUseCase implements ExportDownloadUseCase{
	private final ExportDownloadGateway gateway;
	private final ExportStorage storage;
	private final Clock clock;

	@Override
	public void execute(ExportDownloadRequest request, AnalyticsAuthPrincipal principal,
	                    ExportDownloadPresenter presenter){
		request.validate();
		Export export = gateway.find(request.exportId())
				.filter(found -> found.kind() == request.kind())
				.filter(found -> found.ownedBy(principal.tenantId(), principal.userId()))
				.filter(found -> !found.expired(clock.instant()))
				.orElseThrow(() -> new ExportNotFoundException(request.kind().title() + " not found or expired"));
		if(export.status() == ExportStatus.FAILED){
			throw new ExportConflictException("This " + export.kind().label() + " failed. Start a new one.");
		}
		if(export.status() != ExportStatus.READY){
			throw new ExportConflictException("This " + export.kind().label() + " is not ready yet.");
		}
		ExportDownload download = storage.presignDownload(export);
		presenter.present(new ExportDownloadResponse(export, download));
	}
}

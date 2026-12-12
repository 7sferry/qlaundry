package com.ferry.analytics.webservice.export.download;

import com.ferry.analytics.core.export.download.ExportDownloadRequest;
import com.ferry.analytics.core.export.download.ExportDownloadUseCase;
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
public class ExportDownloadController{
	private final ExportDownloadUseCase exportDownloadUseCase;

	@GetMapping("/analytics/export/download")
	public ResponseEntity<?> downloadExport(ExportDownloadRequest request,
	                                        @AuthenticationPrincipal AnalyticsAuthPrincipal principal){
		WebExportDownloadPresenter presenter = new WebExportDownloadPresenter();
		exportDownloadUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}
}

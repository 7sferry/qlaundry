package com.ferry.analytics.webservice.export.download;

import com.ferry.analytics.core.export.download.ExportDownloadPresenter;
import com.ferry.analytics.core.export.download.ExportDownloadResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebExportDownloadPresenter implements ExportDownloadPresenter{
	private ResponseEntity<ExportDownloadRestResponse> responseEntity;

	@Override
	public void present(ExportDownloadResponse response){
		responseEntity = ResponseEntity.ok(new ExportDownloadRestResponse(response.download().url(),
				response.download().expiresAt().toEpochMilli(), response.export().fileName(),
				response.export().rowCount()));
	}
}

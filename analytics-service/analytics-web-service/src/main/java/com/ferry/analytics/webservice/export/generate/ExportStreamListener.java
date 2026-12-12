package com.ferry.analytics.webservice.export.generate;

import com.ferry.analytics.core.export.generate.ExportGenerateRequest;
import com.ferry.analytics.core.export.generate.ExportGenerateResponse;
import com.ferry.analytics.core.export.generate.ExportGenerateUseCase;
import com.ferry.analytics.gateway.export.ExportJobStore;
import com.ferry.analytics.webservice.event.AnalyticsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class ExportStreamListener implements AnalyticsListener{
	private final ExportGenerateUseCase exportGenerateUseCase;
	private final StringRedisTemplate stringRedisTemplate;
	private final String streamKey;
	private final String group;

	@Override
	public void onBatch(List<MapRecord<String, String, String>> records){
		for(MapRecord<String, String, String> record : records){
			String exportId = record.getValue().get(ExportJobStore.EXPORT_ID_FIELD);
			try{
				StreamExportGeneratePresenter presenter = new StreamExportGeneratePresenter();
				exportGenerateUseCase.execute(new ExportGenerateRequest(exportId), presenter);
				stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
				ExportGenerateResponse response = presenter.getResponse();
				String subject = response.export() == null ? "Export " + exportId :
						response.export().kind().title() + ' ' + exportId;
				if(response.outcome() == ExportGenerateResponse.Outcome.FAILED){
					log.atError().log(() -> subject + " failed (record " + record.getId() + "): " + response.reason());
				}else{
					log.atInfo().log(() -> subject + ' ' + response.outcome() + " (record " + record.getId() + ')' +
							(response.export() == null ? "" : ", " + response.export().rowCount() + " row(s)"));
				}
			}catch(RuntimeException e){
				log.atError().setCause(e).log(() -> "Could not process export " + exportId + " from record " +
						record.getId() + "; it stays pending for the reclaim scheduler");
			}
		}
	}
}

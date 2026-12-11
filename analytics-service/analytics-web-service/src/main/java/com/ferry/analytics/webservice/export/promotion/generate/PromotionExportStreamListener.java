package com.ferry.analytics.webservice.export.promotion.generate;

import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateRequest;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateResponse;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateUseCase;
import com.ferry.analytics.gateway.export.PromotionExportJobStore;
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
public class PromotionExportStreamListener implements AnalyticsListener{
	private final PromotionExportGenerateUseCase promotionExportGenerateUseCase;
	private final StringRedisTemplate stringRedisTemplate;
	private final String streamKey;
	private final String group;

	@Override
	public void onBatch(List<MapRecord<String, String, String>> records){
		for(MapRecord<String, String, String> record : records){
			String exportId = record.getValue().get(PromotionExportJobStore.EXPORT_ID_FIELD);
			try{
				StreamPromotionExportGeneratePresenter presenter = new StreamPromotionExportGeneratePresenter();
				promotionExportGenerateUseCase.execute(new PromotionExportGenerateRequest(exportId), presenter);
				stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
				PromotionExportGenerateResponse response = presenter.getResponse();
				if(response.outcome() == PromotionExportGenerateResponse.Outcome.FAILED){
					log.atError().log(() -> "Promotion export " + exportId + " failed (record " + record.getId() +
							"): " + response.reason());
				}else{
					log.atInfo().log(() -> "Promotion export " + exportId + ' ' + response.outcome() + " (record " +
							record.getId() + ')' + (response.export() == null ? "" :
							", " + response.export().rowCount() + " row(s)"));
				}
			}catch(RuntimeException e){
				log.atError().setCause(e).log(() -> "Could not process promotion export " + exportId +
						" from record " + record.getId() + "; it stays pending for the reclaim scheduler");
			}
		}
	}
}

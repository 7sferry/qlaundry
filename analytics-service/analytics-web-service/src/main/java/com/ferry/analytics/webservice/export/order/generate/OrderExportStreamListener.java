package com.ferry.analytics.webservice.export.order.generate;

import com.ferry.analytics.core.export.order.generate.OrderExportGenerateRequest;
import com.ferry.analytics.core.export.order.generate.OrderExportGenerateResponse;
import com.ferry.analytics.core.export.order.generate.OrderExportGenerateUseCase;
import com.ferry.analytics.gateway.export.OrderExportJobStore;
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
public class OrderExportStreamListener implements AnalyticsListener{
	private final OrderExportGenerateUseCase orderExportGenerateUseCase;
	private final StringRedisTemplate stringRedisTemplate;
	private final String streamKey;
	private final String group;

	@Override
	public void onBatch(List<MapRecord<String, String, String>> records){
		for(MapRecord<String, String, String> record : records){
			String exportId = record.getValue().get(OrderExportJobStore.EXPORT_ID_FIELD);
			try{
				StreamOrderExportGeneratePresenter presenter = new StreamOrderExportGeneratePresenter();
				orderExportGenerateUseCase.execute(new OrderExportGenerateRequest(exportId), presenter);
				stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
				OrderExportGenerateResponse response = presenter.getResponse();
				if(response.outcome() == OrderExportGenerateResponse.Outcome.FAILED){
					log.atError().log(() -> "Order export " + exportId + " failed (record " + record.getId() +
							"): " + response.reason());
				}else{
					log.atInfo().log(() -> "Order export " + exportId + ' ' + response.outcome() + " (record " +
							record.getId() + ')' + (response.export() == null ? "" :
							", " + response.export().rowCount() + " row(s)"));
				}
			}catch(RuntimeException e){
				log.atError().setCause(e).log(() -> "Could not process order export " + exportId + " from record " +
						record.getId() + "; it stays pending for the reclaim scheduler");
			}
		}
	}
}

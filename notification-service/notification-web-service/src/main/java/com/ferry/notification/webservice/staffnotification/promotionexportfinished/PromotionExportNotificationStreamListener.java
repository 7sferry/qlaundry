package com.ferry.notification.webservice.staffnotification.promotionexportfinished;

import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationRequest;
import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationUseCase;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;

import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class PromotionExportNotificationStreamListener
		implements StreamListener<String, MapRecord<String, String, String>>{
	private static final String EVENT_ID_FIELD = "eventId";
	private static final String TENANT_ID_FIELD = "tenantId";
	private static final String PAYLOAD_FIELD = "payload";

	private final PromotionExportNotificationUseCase promotionExportNotificationUseCase;
	private final JsonManager jsonManager;
	private final StringRedisTemplate stringRedisTemplate;
	private final StaffNotificationType type;
	private final String streamKey;
	private final String group;

	@Override
	public void onMessage(@NonNull MapRecord<String, String, String> record){
		try{
			Map<String, String> value = record.getValue();
			PromotionExportNotificationMessage message = jsonManager.readValue(value.get(PAYLOAD_FIELD),
					PromotionExportNotificationMessage.class);
			PromotionExportNotificationRequest request = new PromotionExportNotificationRequest(
					value.get(EVENT_ID_FIELD), value.get(TENANT_ID_FIELD), type, message.exportId(), message.label(),
					message.staffId(), message.staffName());
			StreamPromotionExportNotificationPresenter presenter = new StreamPromotionExportNotificationPresenter();
			promotionExportNotificationUseCase.execute(request, presenter);
			stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
			log.atInfo().log(() -> type + " notification event " + value.get(EVENT_ID_FIELD) + " delivered to " +
					presenter.getDelivered().size() + " staff (record " + record.getId() + ')');
		}catch(RuntimeException e){
			log.atError().setCause(e).log(() -> "Failed to process " + type + " notification for record " +
					record.getId());
		}
	}
}

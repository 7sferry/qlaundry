package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.PromotionExportNotifier;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class RedisPromotionExportNotifier implements PromotionExportNotifier{
	private static final String READY_TYPE = "PROMOTION_EXPORT_READY";
	private static final String FAILED_TYPE = "PROMOTION_EXPORT_FAILED";
	private static final String EVENT_ID_FIELD = "eventId";
	private static final String TYPE_FIELD = "type";
	private static final String TENANT_ID_FIELD = "tenantId";
	private static final String REFERENCE_ID_FIELD = "referenceId";
	private static final String OCCURRED_AT_FIELD = "occurredAt";
	private static final String PAYLOAD_FIELD = "payload";

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonManager jsonManager;
	private final String streamKeyPrefix;

	@Override
	public void ready(PromotionExport export){
		publish(READY_TYPE, export);
	}

	@Override
	public void failed(PromotionExport export){
		publish(FAILED_TYPE, export);
	}

	private void publish(String type, PromotionExport export){
		Instant finishedAt = export.finishedAt() == null ? Instant.now() : export.finishedAt();
		PromotionExportNotificationMessage message = new PromotionExportNotificationMessage(export.exportId(),
				export.tenantId(), export.staffId(), export.staffName(), export.label(), finishedAt.toEpochMilli());
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put(EVENT_ID_FIELD, export.exportId());
		fields.put(TYPE_FIELD, type);
		fields.put(TENANT_ID_FIELD, export.tenantId());
		fields.put(REFERENCE_ID_FIELD, export.exportId());
		fields.put(OCCURRED_AT_FIELD, String.valueOf(finishedAt.toEpochMilli()));
		fields.put(PAYLOAD_FIELD, jsonManager.writeValueAsString(message));
		try{
			stringRedisTemplate.opsForStream().add(StreamRecords.newRecord().in(streamKeyPrefix + type)
					.ofStrings(fields));
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Could not notify staff " + export.staffId() +
					" that promotion export " + export.exportId() + " is " + export.status());
		}
	}
}

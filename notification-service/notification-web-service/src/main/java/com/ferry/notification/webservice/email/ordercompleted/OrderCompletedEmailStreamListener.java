package com.ferry.notification.webservice.email.ordercompleted;

import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailRequest;
import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailUseCase;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class OrderCompletedEmailStreamListener implements StreamListener<String, MapRecord<String, String, String>>{
	private static final String TRIGGER_ID_FIELD = "triggerId";
	private static final String RECIPIENT_FIELD = "recipient";
	private static final String PAYLOAD_FIELD = "payload";

	private final OrderCompletedEmailUseCase orderCompletedEmailUseCase;
	private final JsonManager jsonManager;
	private final StringRedisTemplate stringRedisTemplate;
	private final String streamKey;
	private final String group;

	@Override
	public void onMessage(@NonNull MapRecord<String, String, String> record){
		try{
			Map<String, String> value = record.getValue();
			OrderCompletedEmailMessage message = jsonManager.readValue(value.get(PAYLOAD_FIELD),
					OrderCompletedEmailMessage.class);
			OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(value.get(TRIGGER_ID_FIELD),
					value.get(RECIPIENT_FIELD), message.orderNumber(), message.tenantName(), message.customerName(),
					message.serviceName(), message.totalPrice(), Instant.ofEpochMilli(message.completedAt()),
					timeZone(message.timeZone()));
			StreamOrderCompletedEmailPresenter presenter = new StreamOrderCompletedEmailPresenter();
			orderCompletedEmailUseCase.execute(request, presenter);
			stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
			log.atInfo().log(() -> "Order completed email sent for trigger " + value.get(TRIGGER_ID_FIELD) +
					" and record " + record.getId());
		}catch(RuntimeException e){
			log.atError().setCause(e).log(() -> "Failed to process order completed email for record " +
					record.getId());
		}
	}

	private ZoneId timeZone(String zone){
		if(zone == null || zone.isBlank()){
			return ZoneOffset.UTC;
		}
		try{
			return ZoneId.of(zone);
		}catch(DateTimeException e){
			return ZoneOffset.UTC;
		}
	}

}

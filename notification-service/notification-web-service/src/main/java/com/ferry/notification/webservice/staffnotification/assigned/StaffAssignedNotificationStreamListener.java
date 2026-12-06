package com.ferry.notification.webservice.staffnotification.assigned;

import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationRequest;
import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationUseCase;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;

import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class StaffAssignedNotificationStreamListener implements StreamListener<String, MapRecord<String, String, String>>{
	private static final String EVENT_ID_FIELD = "eventId";
	private static final String TENANT_ID_FIELD = "tenantId";
	private static final String PAYLOAD_FIELD = "payload";

	private final StaffAssignedNotificationUseCase staffAssignedNotificationUseCase;
	private final JsonManager jsonManager;
	private final StringRedisTemplate stringRedisTemplate;
	private final String streamKey;
	private final String group;

	@Override
	public void onMessage(@NonNull MapRecord<String, String, String> record){
		try{
			Map<String, String> value = record.getValue();
			OrderStaffAssignedNotificationMessage message = jsonManager.readValue(value.get(PAYLOAD_FIELD),
					OrderStaffAssignedNotificationMessage.class);
			StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(value.get(EVENT_ID_FIELD),
					value.get(TENANT_ID_FIELD), message.orderId(), message.orderNumber(), message.staffIds(),
					message.assignedBy(), message.assignedByName());
			StreamStaffAssignedNotificationPresenter presenter = new StreamStaffAssignedNotificationPresenter();
			staffAssignedNotificationUseCase.execute(request, presenter);
			stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
			log.atInfo().log(() -> "Staff assigned notification event " + value.get(EVENT_ID_FIELD) +
					" delivered to " + presenter.getDelivered().size() + " staff (record " + record.getId() + ')');
		}catch(RuntimeException e){
			log.atError().setCause(e).log(() -> "Failed to process staff assigned notification for record " + record.getId());
		}
	}

}

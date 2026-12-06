package com.ferry.notification.webservice.staffnotification.stream;

import com.ferry.notification.gateway.staffnotification.StaffNotificationPushMessage;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

import java.nio.charset.StandardCharsets;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class StaffNotificationPushSubscriber implements MessageListener{
	private final StaffNotificationSseHub staffNotificationSseHub;
	private final JsonManager jsonManager;

	@Override
	public void onMessage(@NonNull Message message, byte @Nullable [] pattern){
		try{
			String body = new String(message.getBody(), StandardCharsets.UTF_8);
			staffNotificationSseHub.send(jsonManager.readValue(body, StaffNotificationPushMessage.class));
		}catch(RuntimeException e){
			log.warn("Failed to fan out a staff notification push", e);
		}
	}

}

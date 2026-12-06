package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.push.StaffNotificationPushGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class RedisStaffNotificationPushGateway implements StaffNotificationPushGateway{
	private final StringRedisTemplate stringRedisTemplate;
	private final JsonManager jsonManager;
	private final String channel;

	@Override
	public void push(List<StaffNotification> notifications){
		for(StaffNotification notification : notifications){
			try{
				stringRedisTemplate.convertAndSend(channel,
						jsonManager.writeValueAsString(StaffNotificationPushMessage.from(notification)));
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Failed to push staff notification " + notification.id() +
						" live; it stays listed for the next fetch");
			}
		}
	}

}

package com.ferry.notification.webservice.staffnotification.stream;

import com.ferry.notification.gateway.staffnotification.StaffNotificationPushMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
public class DefaultStaffNotificationSseHub implements StaffNotificationSseHub{
	private static final String READY_EVENT = "ready";
	private static final String NOTIFICATION_EVENT = "notification";
	private static final String EVICTED_EVENT = "evicted";
	private static final String HEARTBEAT_COMMENT = "keep-alive";

	private final Map<String, List<SseEmitter>> emittersByStaff = new ConcurrentHashMap<>();
	private final Duration timeout;
	private final int maxConnectionsPerStaff;

	public DefaultStaffNotificationSseHub(Duration timeout, int maxConnectionsPerStaff){
		this.timeout = timeout;
		this.maxConnectionsPerStaff = maxConnectionsPerStaff;
	}

	@Override
	public SseEmitter subscribe(String tenantId, String staffId){
		String key = keyOf(tenantId, staffId);
		SseEmitter emitter = new SseEmitter(timeout.toMillis());
		emitter.onCompletion(() -> remove(key, emitter));
		emitter.onTimeout(() -> {
			remove(key, emitter);
			emitter.complete();
		});
		emitter.onError(_ -> remove(key, emitter));
		List<SseEmitter> evicted = new CopyOnWriteArrayList<>();
		emittersByStaff.compute(key, (_, existing) -> {
			List<SseEmitter> emitters = existing == null ? new CopyOnWriteArrayList<>() : existing;
			emitters.add(emitter);
			while(emitters.size() > maxConnectionsPerStaff){
				evicted.add(emitters.removeFirst());
			}
			return emitters;
		});
		evicted.forEach(old -> {
			if(deliver(key, old, SseEmitter.event().name(EVICTED_EVENT).data("{}", MediaType.APPLICATION_JSON))){
				old.complete();
			}
		});
		deliver(key, emitter, SseEmitter.event().name(READY_EVENT).data("{}", MediaType.APPLICATION_JSON));
		return emitter;
	}

	@Override
	public void send(StaffNotificationPushMessage message){
		String key = keyOf(message.tenantId(), message.staffId());
		List<SseEmitter> emitters = emittersByStaff.get(key);
		if(emitters == null){
			return;
		}
		StaffNotificationSseEvent event = StaffNotificationSseEvent.from(message);
		emitters.forEach(emitter -> deliver(key, emitter, SseEmitter.event()
				.id(message.notificationId())
				.name(NOTIFICATION_EVENT)
				.data(event, MediaType.APPLICATION_JSON)));
	}

	@Override
	public void heartbeat(){
		emittersByStaff.forEach((key, emitters) ->
				emitters.forEach(emitter -> deliver(key, emitter, SseEmitter.event().comment(HEARTBEAT_COMMENT))));
	}

	private boolean deliver(String key, SseEmitter emitter, SseEmitter.SseEventBuilder event){
		try{
			emitter.send(event);
			return true;
		}catch(IOException | IllegalStateException e){
			log.atDebug().log(() -> "Dropping a closed notification stream: " + e.getMessage());
			remove(key, emitter);
			emitter.completeWithError(e);
			return false;
		}
	}

	private void remove(String key, SseEmitter emitter){
		emittersByStaff.computeIfPresent(key, (_, emitters) -> {
			emitters.remove(emitter);
			return emitters.isEmpty() ? null : emitters;
		});
	}

	private static String keyOf(String tenantId, String staffId){
		return tenantId + ':' + staffId;
	}

}

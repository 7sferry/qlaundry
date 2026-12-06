package com.ferry.notification.webservice.staffnotification.stream;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class StaffNotificationSseHeartbeatScheduler{
	private final StaffNotificationSseHub staffNotificationSseHub;

	@Scheduled(initialDelayString = "${app.notification.sse.heartbeat-seconds}",
			fixedDelayString = "${app.notification.sse.heartbeat-seconds}", timeUnit = TimeUnit.SECONDS)
	public void heartbeat(){
		staffNotificationSseHub.heartbeat();
	}

}

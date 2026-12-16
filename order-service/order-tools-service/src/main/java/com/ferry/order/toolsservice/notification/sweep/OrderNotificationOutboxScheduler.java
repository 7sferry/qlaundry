package com.ferry.order.toolsservice.notification.sweep;

import com.ferry.order.core.notification.sweep.OrderNotificationOutboxSweepResponse;
import com.ferry.order.core.notification.sweep.OrderNotificationOutboxSweepUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class OrderNotificationOutboxScheduler{
	private final OrderNotificationOutboxSweepUseCase notificationOutboxSweepUseCase;

	@Scheduled(initialDelayString = "${app.notification.outbox.sweep-interval-minutes}",
			fixedDelayString = "${app.notification.outbox.sweep-interval-minutes}", timeUnit = TimeUnit.MINUTES)
	public void sweep(){
		OrderNotificationOutboxSweepResponse response = notificationOutboxSweepUseCase.execute();
		if(!response.isEmpty()){
			log.atInfo().log(() -> "Notification outbox sweep: " + response.republished() + " republished, " +
					response.failed() + " still failing");
		}
	}

}

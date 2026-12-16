package com.ferry.order.toolsservice.email.sweep;

import com.ferry.order.core.email.sweep.OrderEmailOutboxSweepResponse;
import com.ferry.order.core.email.sweep.OrderEmailOutboxSweepUseCase;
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
public class OrderEmailOutboxScheduler{
	private final OrderEmailOutboxSweepUseCase emailOutboxSweepUseCase;

	@Scheduled(initialDelayString = "${app.notification.email-outbox.sweep-interval-minutes}",
			fixedDelayString = "${app.notification.email-outbox.sweep-interval-minutes}", timeUnit = TimeUnit.MINUTES)
	public void sweep(){
		OrderEmailOutboxSweepResponse response = emailOutboxSweepUseCase.execute();
		if(!response.isEmpty()){
			log.atInfo().log(() -> "Email outbox sweep: " + response.republished() + " republished, " +
					response.failed() + " still failing");
		}
	}

}

package com.ferry.order.toolsservice.analytics.sweep;

import com.ferry.order.core.analytics.sweep.OrderAnalyticsOutboxSweepResponse;
import com.ferry.order.core.analytics.sweep.OrderAnalyticsOutboxSweepUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

/************************
 * Made by [MR Ferry™]  *
 * on September 2026    *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class OrderAnalyticsOutboxScheduler{
	private final OrderAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase;

	@Scheduled(initialDelayString = "${app.analytics.outbox.sweep-interval-minutes}",
			fixedDelayString = "${app.analytics.outbox.sweep-interval-minutes}", timeUnit = TimeUnit.MINUTES)
	public void sweep(){
		OrderAnalyticsOutboxSweepResponse response = analyticsOutboxSweepUseCase.execute();
		if(!response.isEmpty()){
			log.atInfo().log(() -> "Analytics outbox sweep: " + response.republished() + " republished, " +
					response.failed() + " still failing");
		}
	}

}

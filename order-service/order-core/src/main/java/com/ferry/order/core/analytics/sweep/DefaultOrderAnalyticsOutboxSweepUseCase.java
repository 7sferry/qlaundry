package com.ferry.order.core.analytics.sweep;

import com.ferry.order.core.analytics.OrderAnalyticsOutboxConstant;
import com.ferry.order.domain.analytics.OrderAnalyticsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on September 2026    *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class DefaultOrderAnalyticsOutboxSweepUseCase implements OrderAnalyticsOutboxSweepUseCase{
	private final OrderAnalyticsOutboxSweepGateway gateway;
	private final Duration gracePeriod;
	private final int sweepBatchSize;

	@Override
	public OrderAnalyticsOutboxSweepResponse execute(){
		Instant cutoff = Instant.now().minus(gracePeriod);
		List<OrderAnalyticsEvent> unpublished = gateway.findUnpublishedCreatedBefore(cutoff, sweepBatchSize);
		int republished = 0;
		int failed = 0;
		for(OrderAnalyticsEvent event : unpublished){
			try{
				gateway.republish(event);
				republished++;
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Analytics outbox sweeper could not republish event " + event.id() +
						" for " + event.aggregate() + ' ' + event.aggregateId() + " (attempt " +
						(event.attempts() + 1) + ')');
				gateway.recordFailure(event.recordFailure(errorOf(e), OrderAnalyticsOutboxConstant.SWEEPER_ACTOR));
				failed++;
			}
		}
		return new OrderAnalyticsOutboxSweepResponse(republished, failed);
	}

	private String errorOf(RuntimeException e){
		return e.getMessage() == null ? e.getClass().getName() : e.getClass().getName() + ": " + e.getMessage();
	}

}

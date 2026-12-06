package com.ferry.order.core.notification.sweep;

import com.ferry.order.core.notification.OrderNotificationOutboxConstant;
import com.ferry.order.domain.notification.OrderNotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class DefaultOrderNotificationOutboxSweepUseCase implements OrderNotificationOutboxSweepUseCase{
	private final OrderNotificationOutboxSweepGateway gateway;
	private final Duration gracePeriod;
	private final int sweepBatchSize;

	@Override
	public OrderNotificationOutboxSweepResponse execute(){
		Instant cutoff = Instant.now().minus(gracePeriod);
		List<OrderNotificationEvent> unpublished = gateway.findUnpublishedCreatedBefore(cutoff, sweepBatchSize);
		int republished = 0;
		int failed = 0;
		for(OrderNotificationEvent event : unpublished){
			try{
				gateway.republish(event);
				republished++;
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Notification outbox sweeper could not republish event " + event.id() +
						" for " + event.type() + ' ' + event.referenceId() + " (attempt " + (event.attempts() + 1) + ')');
				gateway.recordFailure(event.recordFailure(errorOf(e), OrderNotificationOutboxConstant.SWEEPER_ACTOR));
				failed++;
			}
		}
		return new OrderNotificationOutboxSweepResponse(republished, failed);
	}

	private String errorOf(RuntimeException e){
		return e.getMessage() == null ? e.getClass().getName() : e.getClass().getName() + ": " + e.getMessage();
	}

}

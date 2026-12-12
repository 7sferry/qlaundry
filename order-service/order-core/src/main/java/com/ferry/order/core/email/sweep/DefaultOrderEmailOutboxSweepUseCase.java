package com.ferry.order.core.email.sweep;

import com.ferry.order.core.email.OrderEmailOutboxConstant;
import com.ferry.order.domain.email.OrderEmailTrigger;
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
public class DefaultOrderEmailOutboxSweepUseCase implements OrderEmailOutboxSweepUseCase{
	private final OrderEmailOutboxSweepGateway gateway;
	private final Duration gracePeriod;
	private final int sweepBatchSize;

	@Override
	public OrderEmailOutboxSweepResponse execute(){
		Instant cutoff = Instant.now().minus(gracePeriod);
		List<OrderEmailTrigger> unpublished = gateway.findUnpublishedCreatedBefore(cutoff, sweepBatchSize);
		int republished = 0;
		int failed = 0;
		for(OrderEmailTrigger trigger : unpublished){
			try{
				gateway.republish(trigger);
				republished++;
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Email outbox sweeper could not republish trigger " + trigger.id() +
						" for " + trigger.type() + ' ' + trigger.referenceId() + " (attempt " + (trigger.attempts() + 1) + ')');
				gateway.recordFailure(trigger.recordFailure(errorOf(e), OrderEmailOutboxConstant.SWEEPER_ACTOR));
				failed++;
			}
		}
		return new OrderEmailOutboxSweepResponse(republished, failed);
	}

	private String errorOf(RuntimeException e){
		return e.getMessage() == null ? e.getClass().getName() : e.getClass().getName() + ": " + e.getMessage();
	}

}

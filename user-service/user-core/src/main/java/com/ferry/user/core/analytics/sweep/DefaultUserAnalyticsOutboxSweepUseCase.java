package com.ferry.user.core.analytics.sweep;

import com.ferry.user.core.analytics.UserAnalyticsOutboxConstant;
import com.ferry.user.domain.analytics.UserAnalyticsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Oktober 2026      *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class DefaultUserAnalyticsOutboxSweepUseCase implements UserAnalyticsOutboxSweepUseCase{
	private final UserAnalyticsOutboxSweepGateway gateway;
	private final Duration gracePeriod;
	private final int sweepBatchSize;

	@Override
	public UserAnalyticsOutboxSweepResponse execute(){
		Instant cutoff = Instant.now().minus(gracePeriod);
		List<UserAnalyticsEvent> unpublished = gateway.findUnpublishedCreatedBefore(cutoff, sweepBatchSize);
		int republished = 0;
		int failed = 0;
		for(UserAnalyticsEvent event : unpublished){
			try{
				gateway.republish(event);
				republished++;
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Analytics outbox sweeper could not republish event " + event.id() +
						" for " + event.aggregate() + ' ' + event.aggregateId() + " (attempt " +
						(event.attempts() + 1) + ')');
				gateway.recordFailure(event.recordFailure(errorOf(e), UserAnalyticsOutboxConstant.SWEEPER_ACTOR));
				failed++;
			}
		}
		return new UserAnalyticsOutboxSweepResponse(republished, failed);
	}

	private String errorOf(RuntimeException e){
		return e.getMessage() == null ? e.getClass().getName() : e.getClass().getName() + ": " + e.getMessage();
	}

}

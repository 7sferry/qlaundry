package com.ferry.user.gateway.analytics;

import com.ferry.user.core.analytics.UserAnalyticsEvent;
import com.ferry.user.core.analytics.UserAnalyticsPublisher;
import com.ferry.user.gateway.analytics.entity.UserAnalyticsEventJpa;
import com.ferry.user.gateway.analytics.repository.UserAnalyticsEventJpaRepository;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/************************
 * Made by [MR Ferry™]  *
 * on Oktober 2026      *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class RedisUserAnalyticsPublisher implements UserAnalyticsPublisher{
	private final UserAnalyticsEventJpaRepository analyticsEventJpaRepository;
	private final UserAnalyticsStreamWriter analyticsStreamWriter;
	private final IdGenerator idGenerator;
	private final JsonManager jsonManager;
	private final PlatformTransactionManager transactionManager;

	@Override
	public com.ferry.user.domain.analytics.UserAnalyticsEvent save(UserAnalyticsEvent config){
		String payload = jsonManager.writeValueAsString(config.payload());
		com.ferry.user.domain.analytics.UserAnalyticsEvent event = com.ferry.user.domain.analytics.UserAnalyticsEvent.create(config.aggregate(), config.type(), config.tenantId(),
				config.aggregateId(), config.aggregateVersion(), payload, config.actor());
		String id = idGenerator.generateId();
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		return transactionTemplate.execute(_ -> {
			UserAnalyticsEventJpa saved = analyticsEventJpaRepository.saveAndFlush(UserAnalyticsEventJpa.construct(id, event));
			return UserAnalyticsEventJpa.construct(saved);
		});
	}

	@Override
	public void publish(com.ferry.user.domain.analytics.UserAnalyticsEvent event){
		if(TransactionSynchronizationManager.isSynchronizationActive()){
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
				@Override
				public void afterCommit(){
					publishToStream(event);
				}
			});
			return;
		}
		publishToStream(event);
	}

	private void publishToStream(com.ferry.user.domain.analytics.UserAnalyticsEvent event){
		try{
			analyticsStreamWriter.append(event);
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Failed to publish analytics event " + event.id() + " to stream " +
					analyticsStreamWriter.streamOf(event) + "; the outbox sweeper will retry");
			return;
		}
		Thread.ofVirtual().start(() -> {
			try{
				analyticsStreamWriter.markPublished(event, event.createdBy());
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Analytics event " + event.id() + " reached the stream but could " +
						"not be marked published; the sweeper will republish it harmlessly");
			}
		});
	}

}

package com.ferry.order.gateway.notification;

import com.ferry.order.core.notification.OrderNotificationDraft;
import com.ferry.order.core.notification.OrderNotificationPublisher;
import com.ferry.order.domain.notification.OrderNotificationEvent;
import com.ferry.order.gateway.notification.entity.OrderNotificationEventJpa;
import com.ferry.order.gateway.notification.repository.OrderNotificationEventJpaRepository;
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
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class RedisOrderNotificationPublisher implements OrderNotificationPublisher{
	private final OrderNotificationEventJpaRepository notificationEventJpaRepository;
	private final OrderNotificationStreamWriter notificationStreamWriter;
	private final IdGenerator idGenerator;
	private final JsonManager jsonManager;
	private final PlatformTransactionManager transactionManager;

	@Override
	public OrderNotificationEvent save(OrderNotificationDraft draft){
		String payload = jsonManager.writeValueAsString(draft.payload());
		OrderNotificationEvent event = OrderNotificationEvent.create(draft.type(), draft.tenantId(),
				draft.referenceId(), payload, draft.actor());
		String id = idGenerator.generateId();
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		return transactionTemplate.execute(_ -> {
			OrderNotificationEventJpa saved = notificationEventJpaRepository.saveAndFlush(
					OrderNotificationEventJpa.construct(id, event));
			return OrderNotificationEventJpa.construct(saved);
		});
	}

	@Override
	public void publish(OrderNotificationEvent event){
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

	private void publishToStream(OrderNotificationEvent event){
		try{
			notificationStreamWriter.append(event);
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Failed to publish notification event " + event.id() + " to stream " +
					notificationStreamWriter.streamOf(event) + "; the outbox sweeper will retry");
			return;
		}
		Thread.ofVirtual().start(() -> {
			try{
				notificationStreamWriter.markPublished(event, event.createdBy());
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Notification event " + event.id() +
						" reached the stream but could not be marked published; the sweeper will republish it harmlessly");
			}
		});
	}

}

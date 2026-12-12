package com.ferry.order.gateway.email;

import com.ferry.order.core.email.OrderEmailDraft;
import com.ferry.order.core.email.OrderEmailPublisher;
import com.ferry.order.domain.email.OrderEmailTrigger;
import com.ferry.order.gateway.email.entity.OrderEmailTriggerJpa;
import com.ferry.order.gateway.email.repository.OrderEmailTriggerJpaRepository;
import com.ferry.utils.crypto.CryptoTool;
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
public class RedisOrderEmailPublisher implements OrderEmailPublisher{
	private final OrderEmailTriggerJpaRepository emailTriggerJpaRepository;
	private final OrderEmailStreamWriter emailStreamWriter;
	private final IdGenerator idGenerator;
	private final JsonManager jsonManager;
	private final CryptoTool cryptoTool;
	private final PlatformTransactionManager transactionManager;

	@Override
	public OrderEmailTrigger save(OrderEmailDraft draft){
		String payload = jsonManager.writeValueAsString(draft.payload());
		OrderEmailTrigger trigger = OrderEmailTrigger.create(draft.type(), draft.tenantId(), draft.referenceId(),
				draft.recipient(), payload, draft.actor());
		String id = idGenerator.generateId();
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		return transactionTemplate.execute(_ -> {
			OrderEmailTriggerJpa saved = emailTriggerJpaRepository.saveAndFlush(
					OrderEmailTriggerJpa.construct(id, trigger, cryptoTool));
			return OrderEmailTriggerJpa.construct(saved, cryptoTool);
		});
	}

	@Override
	public void publish(OrderEmailTrigger trigger){
		if(TransactionSynchronizationManager.isSynchronizationActive()){
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
				@Override
				public void afterCommit(){
					publishToStream(trigger);
				}
			});
			return;
		}
		publishToStream(trigger);
	}

	private void publishToStream(OrderEmailTrigger trigger){
		try{
			emailStreamWriter.append(trigger);
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Failed to publish email trigger " + trigger.id() + " to stream " +
					emailStreamWriter.streamOf(trigger) + "; the outbox sweeper will retry");
			return;
		}
		Thread.ofVirtual().start(() -> {
			try{
				emailStreamWriter.markPublished(trigger, trigger.createdBy());
			}catch(RuntimeException e){
				log.atWarn().setCause(e).log(() -> "Email trigger " + trigger.id() +
						" reached the stream but could not be marked published; the sweeper will republish it");
			}
		});
	}

}

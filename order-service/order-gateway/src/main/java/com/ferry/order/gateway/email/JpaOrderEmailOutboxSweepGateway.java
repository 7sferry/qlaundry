package com.ferry.order.gateway.email;

import com.ferry.order.core.email.OrderEmailOutboxConstant;
import com.ferry.order.core.email.sweep.OrderEmailOutboxSweepGateway;
import com.ferry.order.domain.email.OrderEmailTrigger;
import com.ferry.order.domain.email.OrderEmailTriggerStatus;
import com.ferry.order.gateway.email.entity.OrderEmailTriggerJpa;
import com.ferry.order.gateway.email.repository.OrderEmailTriggerJpaRepository;
import com.ferry.utils.crypto.CryptoTool;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaOrderEmailOutboxSweepGateway implements OrderEmailOutboxSweepGateway{
	private final OrderEmailTriggerJpaRepository emailTriggerJpaRepository;
	private final OrderEmailStreamWriter emailStreamWriter;
	private final CryptoTool cryptoTool;
	private final PlatformTransactionManager transactionManager;

	@Override
	public List<OrderEmailTrigger> findUnpublishedCreatedBefore(Instant cutoff, int limit){
		return emailTriggerJpaRepository.findStale(OrderEmailTriggerStatus.CREATED.getValue(), cutoff,
						PageRequest.ofSize(limit))
				.stream()
				.map(entity -> OrderEmailTriggerJpa.construct(entity, cryptoTool))
				.toList();
	}

	@Override
	public void republish(OrderEmailTrigger trigger){
		emailStreamWriter.append(trigger);
		emailStreamWriter.markPublished(trigger, OrderEmailOutboxConstant.SWEEPER_ACTOR);
	}

	@Override
	public void recordFailure(OrderEmailTrigger trigger){
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		transactionTemplate.executeWithoutResult(_ ->
				emailTriggerJpaRepository.recordFailure(trigger.id(), OrderEmailTriggerStatus.CREATED.getValue(),
						trigger.lastError(), trigger.updatedBy(), trigger.updatedAt()));
	}

}

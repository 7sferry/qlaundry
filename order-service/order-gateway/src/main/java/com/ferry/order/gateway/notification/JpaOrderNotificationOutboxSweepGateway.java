package com.ferry.order.gateway.notification;

import com.ferry.order.core.notification.OrderNotificationOutboxConstant;
import com.ferry.order.core.notification.sweep.OrderNotificationOutboxSweepGateway;
import com.ferry.order.domain.notification.OrderNotificationEvent;
import com.ferry.order.domain.notification.OrderNotificationEventStatus;
import com.ferry.order.gateway.notification.entity.OrderNotificationEventJpa;
import com.ferry.order.gateway.notification.repository.OrderNotificationEventJpaRepository;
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
public class JpaOrderNotificationOutboxSweepGateway implements OrderNotificationOutboxSweepGateway{
	private final OrderNotificationEventJpaRepository notificationEventJpaRepository;
	private final OrderNotificationStreamWriter notificationStreamWriter;
	private final PlatformTransactionManager transactionManager;

	@Override
	public List<OrderNotificationEvent> findUnpublishedCreatedBefore(Instant cutoff, int limit){
		return notificationEventJpaRepository.findStale(OrderNotificationEventStatus.CREATED.getValue(), cutoff,
						PageRequest.ofSize(limit))
				.stream()
				.map(OrderNotificationEventJpa::construct)
				.toList();
	}

	@Override
	public void republish(OrderNotificationEvent event){
		notificationStreamWriter.append(event);
		notificationStreamWriter.markPublished(event, OrderNotificationOutboxConstant.SWEEPER_ACTOR);
	}

	@Override
	public void recordFailure(OrderNotificationEvent event){
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		transactionTemplate.executeWithoutResult(_ ->
				notificationEventJpaRepository.recordFailure(event.id(), OrderNotificationEventStatus.CREATED.getValue(),
						event.lastError(), event.updatedBy(), event.updatedAt()));
	}

}

package com.ferry.order.gateway.notification;

import com.ferry.order.domain.notification.OrderNotificationEvent;
import com.ferry.order.domain.notification.OrderNotificationEventStatus;
import com.ferry.order.gateway.notification.repository.OrderNotificationEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderNotificationStreamWriter implements OrderNotificationStreamWriter{
	private static final String EVENT_ID_FIELD = "eventId";
	private static final String TYPE_FIELD = "type";
	private static final String TENANT_ID_FIELD = "tenantId";
	private static final String REFERENCE_ID_FIELD = "referenceId";
	private static final String OCCURRED_AT_FIELD = "occurredAt";
	private static final String PAYLOAD_FIELD = "payload";

	private final StringRedisTemplate stringRedisTemplate;
	private final OrderNotificationEventJpaRepository notificationEventJpaRepository;
	private final PlatformTransactionManager transactionManager;
	private final String streamKeyPrefix;

	@Override
	public String streamOf(OrderNotificationEvent event){
		return streamKeyPrefix + event.type().name();
	}

	@Override
	public void append(OrderNotificationEvent event){
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put(EVENT_ID_FIELD, event.id());
		fields.put(TYPE_FIELD, event.type().name());
		fields.put(TENANT_ID_FIELD, event.tenantId());
		fields.put(REFERENCE_ID_FIELD, event.referenceId());
		fields.put(OCCURRED_AT_FIELD, String.valueOf(event.occurredAt().toEpochMilli()));
		fields.put(PAYLOAD_FIELD, event.payload());
		stringRedisTemplate.opsForStream().add(StreamRecords.newRecord().in(streamOf(event)).ofStrings(fields));
	}

	@Override
	public void markPublished(OrderNotificationEvent event, String updatedBy){
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		transactionTemplate.executeWithoutResult(_ -> notificationEventJpaRepository.transition(event.id(),
				OrderNotificationEventStatus.CREATED.getValue(), OrderNotificationEventStatus.PUBLISHED.getValue(),
				updatedBy, Instant.now()));
	}

}

package com.ferry.order.gateway.email;

import com.ferry.order.domain.email.OrderEmailTrigger;
import com.ferry.order.domain.email.OrderEmailTriggerStatus;
import com.ferry.order.gateway.email.repository.OrderEmailTriggerJpaRepository;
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
public class DefaultOrderEmailStreamWriter implements OrderEmailStreamWriter{
	private static final String TRIGGER_ID_FIELD = "triggerId";
	private static final String TYPE_FIELD = "type";
	private static final String RECIPIENT_FIELD = "recipient";
	private static final String PAYLOAD_FIELD = "payload";

	private final StringRedisTemplate stringRedisTemplate;
	private final OrderEmailTriggerJpaRepository emailTriggerJpaRepository;
	private final PlatformTransactionManager transactionManager;
	private final String streamKeyPrefix;

	@Override
	public String streamOf(OrderEmailTrigger trigger){
		return streamKeyPrefix + trigger.type().name();
	}

	@Override
	public void append(OrderEmailTrigger trigger){
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put(TRIGGER_ID_FIELD, trigger.id());
		fields.put(TYPE_FIELD, trigger.type().name());
		fields.put(RECIPIENT_FIELD, trigger.recipientValue());
		fields.put(PAYLOAD_FIELD, trigger.payload());
		stringRedisTemplate.opsForStream().add(StreamRecords.newRecord().in(streamOf(trigger)).ofStrings(fields));
	}

	@Override
	public void markPublished(OrderEmailTrigger trigger, String updatedBy){
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
		transactionTemplate.executeWithoutResult(_ -> emailTriggerJpaRepository.transition(trigger.id(),
				OrderEmailTriggerStatus.CREATED.getValue(), OrderEmailTriggerStatus.PUBLISHED.getValue(),
				updatedBy, Instant.now()));
	}

}

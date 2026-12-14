package com.ferry.notification.webservice.streamreclaim;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessage;
import org.springframework.data.redis.connection.stream.PendingMessages;
import org.springframework.data.redis.connection.stream.StreamInfo;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class NotificationStreamReclaimScheduler{
	public static final String DLQ_SUFFIX = ":dlq";
	private static final String ORIGINAL_RECORD_ID_FIELD = "originalRecordId";
	private static final String DELIVERY_COUNT_FIELD = "deliveryCount";
	private static final String LAST_ERROR_FIELD = "lastError";

	private final StringRedisTemplate stringRedisTemplate;
	private final Map<String, StreamListener<String, MapRecord<String, String, String>>> listenersByStream;
	private final String group;
	private final String consumer;
	private final int maxDeliveries;
	private final Duration reclaimMinIdle;
	private final long reclaimBatchSize;
	private final Duration consumerMaxIdle;

	@Scheduled(initialDelayString = "${app.notification.stream.reclaim.interval-minutes}",
			fixedDelayString = "${app.notification.stream.reclaim.interval-minutes}", timeUnit = TimeUnit.MINUTES)
	public void reclaim(){
		listenersByStream.forEach((streamKey, listener) -> {
			try{
				reclaim(streamKey, listener);
				removeIdleConsumers(streamKey);
			}catch(RuntimeException e){
				log.atWarn().log(() -> "Could not reclaim pending entries of stream " + streamKey + ": " +
						e.getMessage());
			}
		});
	}

	private void reclaim(String streamKey, StreamListener<String, MapRecord<String, String, String>> listener){
		StreamOperations<String, String, String> streams = stringRedisTemplate.opsForStream();
		PendingMessages pending = streams.pending(streamKey, group, Range.unbounded(), reclaimBatchSize);
		for(PendingMessage message : pending){
			if(message.getElapsedTimeSinceLastDelivery().compareTo(reclaimMinIdle) < 0){
				continue;
			}
			List<MapRecord<String, String, String>> claimed = streams.claim(streamKey, group, consumer,
					reclaimMinIdle, message.getId());
			for(MapRecord<String, String, String> record : claimed){
				if(message.getTotalDeliveryCount() >= maxDeliveries){
					deadLetter(streams, streamKey, record, message.getTotalDeliveryCount());
				}else{
					listener.onMessage(record);
				}
			}
		}
	}

	private void deadLetter(StreamOperations<String, String, String> streams, String streamKey,
	                        MapRecord<String, String, String> record, long deliveryCount){
		Map<String, String> fields = new LinkedHashMap<>(record.getValue());
		fields.put(ORIGINAL_RECORD_ID_FIELD, record.getId().getValue());
		fields.put(DELIVERY_COUNT_FIELD, String.valueOf(deliveryCount));
		fields.put(LAST_ERROR_FIELD, "Gave up after " + deliveryCount +
				" deliveries; grep notification-web-service.log for record " + record.getId().getValue());
		String deadLetterStream = streamKey + DLQ_SUFFIX;
		streams.add(StreamRecords.newRecord().in(deadLetterStream).ofStrings(fields));
		streams.acknowledge(streamKey, group, record.getId());
		log.error("Moved record {} from {} to {} after {} deliveries", record.getId().getValue(), streamKey,
				deadLetterStream, deliveryCount);
	}

	private void removeIdleConsumers(String streamKey){
		StreamOperations<String, String, String> streams = stringRedisTemplate.opsForStream();
		for(StreamInfo.XInfoConsumer info : streams.consumers(streamKey, group)){
			if(info.consumerName().equals(consumer) || info.pendingCount() > 0 ||
					info.idleTime().compareTo(consumerMaxIdle) < 0){
				continue;
			}
			streams.deleteConsumer(streamKey, Consumer.from(group, info.consumerName()));
			log.info("Removed consumer {} of group {} from stream {} after {} idle", info.consumerName(), group,
					streamKey, info.idleTime());
		}
	}

}

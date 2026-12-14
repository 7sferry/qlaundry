package com.ferry.analytics.webservice.event.reclaim;

import com.ferry.analytics.webservice.event.AnalyticsListener;
import com.ferry.analytics.webservice.event.AnalyticsStreamConstant;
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
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/************************
 * Made by [MR Ferry™]  *
 * on September 2026    *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class AnalyticsPelReclaimScheduler{
	private static final String ORIGINAL_RECORD_ID_FIELD = "originalRecordId";
	private static final String DELIVERY_COUNT_FIELD = "deliveryCount";
	private static final String LAST_ERROR_FIELD = "lastError";

	private final StringRedisTemplate stringRedisTemplate;
	private final Map<String, AnalyticsListener> listenersByStream;
	private final String group;
	private final String consumer;
	private final int maxDeliveries;
	private final Duration reclaimMinIdle;
	private final long reclaimBatchSize;
	private final Duration consumerMaxIdle;

	@Scheduled(initialDelayString = "${app.analytics.stream.event.reclaim.interval-minutes}",
			fixedDelayString = "${app.analytics.stream.event.reclaim.interval-minutes}", timeUnit = TimeUnit.MINUTES)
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

	private void reclaim(String streamKey, AnalyticsListener listener){
		StreamOperations<String, Object, Object> streams = stringRedisTemplate.opsForStream();
		PendingMessages pending = streams.pending(streamKey, group, Range.unbounded(), reclaimBatchSize);
		for(PendingMessage message : pending){
			if(message.getElapsedTimeSinceLastDelivery().compareTo(reclaimMinIdle) < 0){
				continue;
			}
			List<MapRecord<String, Object, Object>> claimed = streams.claim(streamKey, group, consumer,
					reclaimMinIdle, message.getId());
			for(MapRecord<String, Object, Object> record : claimed){
				if(message.getTotalDeliveryCount() >= maxDeliveries){
					deadLetter(streams, streamKey, record, message.getTotalDeliveryCount());
					continue;
				}
				MapRecord<String, String, String> single = StreamRecords.newRecord()
						.in(streamKey)
						.withId(record.getId())
						.ofStrings(asStrings(record.getValue()));
				listener.onBatch(List.of(single));
			}
		}
	}

	private void deadLetter(StreamOperations<String, Object, Object> streams, String streamKey,
	                        MapRecord<String, Object, Object> record, long deliveryCount){
		String recordId = record.getId().getValue();
		Map<String, String> fields = asStrings(record.getValue());
		fields.put(ORIGINAL_RECORD_ID_FIELD, recordId);
		fields.put(DELIVERY_COUNT_FIELD, String.valueOf(deliveryCount));
		fields.put(LAST_ERROR_FIELD, "Gave up after " + deliveryCount
				+ " deliveries; grep analytics-web-service.log for record " + recordId);
		String deadLetterStream = streamKey + AnalyticsStreamConstant.DLQ_SUFFIX;
		streams.add(StreamRecords.newRecord().in(deadLetterStream).ofStrings(fields));
		streams.acknowledge(streamKey, group, record.getId());
		log.atError().log(() -> "Moved analytics event " + fields.get(AnalyticsStreamConstant.EVENT_ID_FIELD) +
				" (record " + recordId + ") from " + streamKey + " to " + deadLetterStream + " after " +
				deliveryCount + " deliveries");
	}

	private void removeIdleConsumers(String streamKey){
		StreamOperations<String, Object, Object> streams = stringRedisTemplate.opsForStream();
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

	private static Map<String, String> asStrings(Map<Object, Object> value){
		Map<String, String> fields = new LinkedHashMap<>();
		value.forEach((key, field) -> fields.put(String.valueOf(key), String.valueOf(field)));
		return fields;
	}

}

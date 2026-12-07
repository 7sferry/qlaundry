package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.common.exception.OrderExportUnavailableException;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.utils.json.JsonManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class OrderExportJobStore{
	public static final String EXPORT_ID_FIELD = "exportId";
	public static final String TENANT_ID_FIELD = "tenantId";

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonManager jsonManager;
	private final String jobKeyPrefix;
	private final String activeKeyPrefix;
	private final String streamKey;
	private final Duration activeTtl;

	public Optional<OrderExport> find(String exportId){
		return redis("read", () -> Optional.ofNullable(stringRedisTemplate.opsForValue().get(jobKey(exportId)))
				.map(json -> jsonManager.readValue(json, OrderExportJob.class).construct()));
	}

	public void save(OrderExport export){
		Duration ttl = Duration.between(Instant.now(), export.expiresAt());
		redis("save", () -> {
			if(ttl.isNegative() || ttl.isZero()){
				return stringRedisTemplate.delete(jobKey(export.exportId()));
			}
			stringRedisTemplate.opsForValue().set(jobKey(export.exportId()),
					jsonManager.writeValueAsString(OrderExportJob.construct(export)), ttl);
			return true;
		});
	}

	public boolean reserve(OrderExport export){
		return redis("reserve", () -> Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
				.setIfAbsent(activeKey(export), export.exportId(), activeTtl)));
	}

	public void release(OrderExport export){
		redis("release", () -> {
			String key = activeKey(export);
			if(export.exportId().equals(stringRedisTemplate.opsForValue().get(key))){
				stringRedisTemplate.delete(key);
			}
			return true;
		});
	}

	public void enqueue(OrderExport export){
		redis("queue", () -> stringRedisTemplate.opsForStream().add(StreamRecords.newRecord()
				.in(streamKey)
				.ofStrings(Map.of(EXPORT_ID_FIELD, export.exportId(), TENANT_ID_FIELD, export.tenantId()))));
	}

	private String jobKey(String exportId){
		return jobKeyPrefix + exportId;
	}

	private String activeKey(OrderExport export){
		return activeKeyPrefix + export.tenantId() + ':' + export.staffId();
	}

	private <T> T redis(String action, Supplier<T> call){
		try{
			return call.get();
		}catch(RuntimeException e){
			throw new OrderExportUnavailableException("Could not " + action + " the order export job", e);
		}
	}
}

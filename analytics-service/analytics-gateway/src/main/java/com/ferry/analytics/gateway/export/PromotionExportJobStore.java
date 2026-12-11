package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.common.exception.PromotionExportUnavailableException;
import com.ferry.analytics.domain.export.PromotionExport;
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
public class PromotionExportJobStore{
	public static final String EXPORT_ID_FIELD = "exportId";
	public static final String TENANT_ID_FIELD = "tenantId";

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonManager jsonManager;
	private final String jobKeyPrefix;
	private final String activeKeyPrefix;
	private final String streamKey;
	private final Duration activeTtl;

	public Optional<PromotionExport> find(String exportId){
		return redis("read", () -> Optional.ofNullable(stringRedisTemplate.opsForValue().get(jobKey(exportId)))
				.map(json -> jsonManager.readValue(json, PromotionExportJob.class).construct()));
	}

	public void save(PromotionExport export){
		Duration ttl = Duration.between(Instant.now(), export.expiresAt());
		redis("save", () -> {
			if(ttl.isNegative() || ttl.isZero()){
				return stringRedisTemplate.delete(jobKey(export.exportId()));
			}
			stringRedisTemplate.opsForValue().set(jobKey(export.exportId()),
					jsonManager.writeValueAsString(PromotionExportJob.construct(export)), ttl);
			return true;
		});
	}

	public boolean reserve(PromotionExport export){
		return redis("reserve", () -> Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
				.setIfAbsent(activeKey(export), export.exportId(), activeTtl)));
	}

	public void release(PromotionExport export){
		redis("release", () -> {
			String key = activeKey(export);
			if(export.exportId().equals(stringRedisTemplate.opsForValue().get(key))){
				stringRedisTemplate.delete(key);
			}
			return true;
		});
	}

	public void enqueue(PromotionExport export){
		redis("queue", () -> stringRedisTemplate.opsForStream().add(StreamRecords.newRecord()
				.in(streamKey)
				.ofStrings(Map.of(EXPORT_ID_FIELD, export.exportId(), TENANT_ID_FIELD, export.tenantId()))));
	}

	private String jobKey(String exportId){
		return jobKeyPrefix + exportId;
	}

	private String activeKey(PromotionExport export){
		return activeKeyPrefix + export.tenantId() + ':' + export.staffId();
	}

	private <T> T redis(String action, Supplier<T> call){
		try{
			return call.get();
		}catch(RuntimeException e){
			throw new PromotionExportUnavailableException("Could not " + action + " the promotion export job", e);
		}
	}
}

package com.ferry.analytics.gateway.export;

import com.ferry.analytics.domain.common.exception.ExportUnavailableException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportFilter;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.OrderExportFilter;
import com.ferry.analytics.domain.export.PromotionExportFilter;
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
public class ExportJobStore{
	public static final String EXPORT_ID_FIELD = "exportId";
	public static final String TENANT_ID_FIELD = "tenantId";

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonManager jsonManager;
	private final ExportKeys keys;

	public Optional<Export> find(String exportId){
		try{
			return Optional.ofNullable(stringRedisTemplate.opsForValue().get(jobKey(exportId)))
					.map(json -> {
						ExportJob job = jsonManager.readValue(json, ExportJob.class);
						ExportKind kind = ExportKind.valueOf(job.kind());
						return job.construct(kind, readFilter(kind, job.filter()));
					});
		}catch(RuntimeException e){
			throw new ExportUnavailableException("Could not read the export job " + exportId, e);
		}
	}

	public void save(Export export){
		Duration ttl = Duration.between(Instant.now(), export.expiresAt());
		redis(export.kind(), "save", () -> {
			String key = jobKey(export.exportId());
			if(ttl.isNegative() || ttl.isZero()){
				return stringRedisTemplate.delete(key);
			}
			ExportJob job = ExportJob.construct(export, writeFilter(export.filter()));
			stringRedisTemplate.opsForValue().set(key, jsonManager.writeValueAsString(job), ttl);
			return true;
		});
	}

	public boolean isReserved(Export export){
		return redis(export.kind(), "reserve", () -> Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
				.setIfAbsent(activeKey(export), export.exportId(), keys.activeTtl())));
	}

	public void release(Export export){
		redis(export.kind(), "release", () -> {
			String key = activeKey(export);
			if(export.exportId().equals(stringRedisTemplate.opsForValue().get(key))){
				stringRedisTemplate.delete(key);
			}
			return true;
		});
	}

	public void enqueue(Export export){
		redis(export.kind(), "queue", () -> stringRedisTemplate.opsForStream().add(StreamRecords.newRecord()
				.in(keys.streamKey())
				.ofStrings(Map.of(EXPORT_ID_FIELD, export.exportId(), TENANT_ID_FIELD, export.tenantId()))));
	}

	private String writeFilter(ExportFilter filter){
		return switch(filter){
			case OrderExportFilter order -> order.allServices() ? null : jsonManager.writeValueAsString(order);
			case PromotionExportFilter _ -> null;
		};
	}

	private ExportFilter readFilter(ExportKind kind, String json){
		if(json == null || json.isBlank()){
			return ExportFilter.none(kind);
		}
		return switch(kind){
			case ORDER -> jsonManager.readValue(json, OrderExportFilter.class);
			case PROMOTION -> new PromotionExportFilter();
		};
	}

	private String jobKey(String exportId){
		return keys.jobKeyPrefix() + exportId;
	}

	private String activeKey(Export export){
		return keys.activeKeyPrefix() + export.kind().name() + ':' + export.tenantId() + ':' +
				export.staffId();
	}

	private <T> T redis(ExportKind kind, String action, Supplier<T> call){
		try{
			return call.get();
		}catch(RuntimeException e){
			throw new ExportUnavailableException(kind, "Could not " + action + " the " + kind.label() + " job", e);
		}
	}
}

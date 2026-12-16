package com.ferry.analytics.toolsservice.config;

import com.ferry.analytics.domain.event.AnalyticsAggregate;
import com.ferry.analytics.toolsservice.event.AnalyticsToolsStreamConstant;
import com.ferry.analytics.toolsservice.event.streamtrim.AnalyticsStreamTrimScheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Configuration
@EnableScheduling
public class AnalyticsSchedulerConfig{

	@Bean
	AnalyticsStreamTrimScheduler analyticsStreamTrimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                          @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                          @Value("${app.analytics.export.stream-key}") String exportStreamKey,
	                                                          @Value("${app.analytics.stream.event.retention-days}") long retentionDays){
		List<String> eventStreams = Stream.concat(Stream.of(AnalyticsAggregate.values())
						.map(aggregate -> streamKeyPrefix + aggregate.name()),
						Stream.of(exportStreamKey))
				.toList();
		List<String> streamKeys = Stream.concat(eventStreams.stream(),
						eventStreams.stream().map(key -> key + AnalyticsToolsStreamConstant.DLQ_SUFFIX))
				.toList();
		AnalyticsStreamTrimScheduler scheduler = new AnalyticsStreamTrimScheduler(stringRedisTemplate, streamKeys,
				Duration.ofDays(retentionDays));
		Thread.startVirtualThread(scheduler::trimOldEntries);
		return scheduler;
	}

}

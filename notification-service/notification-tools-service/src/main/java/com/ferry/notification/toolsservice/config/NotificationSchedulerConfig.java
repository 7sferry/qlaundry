package com.ferry.notification.toolsservice.config;

import com.ferry.notification.domain.EmailType;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import com.ferry.notification.toolsservice.NotificationToolsProfile;
import com.ferry.notification.toolsservice.email.streamtrim.EmailStreamTrimScheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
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
@Profile(NotificationToolsProfile.SCHEDULERS)
public class NotificationSchedulerConfig{

	@Bean
	EmailStreamTrimScheduler emailStreamTrimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                   @Value("${app.notification.stream.email.key}") String streamKeyPrefix,
	                                                   @Value("${app.notification.stream.staff.key}") String staffStreamKeyPrefix,
	                                                   @Value("${app.notification.stream.email.retention-days}") long retentionDays){
		List<String> consumedStreams = Stream.concat(
				Stream.of(EmailType.TENANT_REGISTRATION, EmailType.FORGOTTEN_PASSWORD, EmailType.PASSWORD_CHANGED,
								EmailType.ORDER_COMPLETED)
						.map(type -> streamKeyPrefix + type.name()),
				Stream.of(StaffNotificationType.values()).map(type -> staffStreamKeyPrefix + type.name()))
				.toList();
		List<String> streamKeys = Stream.concat(consumedStreams.stream(),
						consumedStreams.stream().map(key -> key + EmailStreamTrimScheduler.DLQ_SUFFIX))
				.toList();
		EmailStreamTrimScheduler scheduler = new EmailStreamTrimScheduler(stringRedisTemplate, streamKeys, Duration.ofDays(retentionDays));
		Thread.startVirtualThread(scheduler::trimOldEntries);
		return scheduler;
	}

}

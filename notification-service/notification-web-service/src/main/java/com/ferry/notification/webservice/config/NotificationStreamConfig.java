package com.ferry.notification.webservice.config;

import com.ferry.notification.core.email.forgottenpassword.ForgottenPasswordEmailUseCase;
import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailUseCase;
import com.ferry.notification.core.email.passwordchanged.PasswordChangedEmailUseCase;
import com.ferry.notification.core.email.tenantregistration.TenantRegistrationEmailUseCase;
import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationUseCase;
import com.ferry.notification.core.staffnotification.exportfinished.OrderExportNotificationUseCase;
import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationUseCase;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import com.ferry.notification.domain.EmailType;
import com.ferry.notification.webservice.email.forgottenpassword.ForgottenPasswordEmailStreamListener;
import com.ferry.notification.webservice.email.ordercompleted.OrderCompletedEmailStreamListener;
import com.ferry.notification.webservice.email.passwordchanged.PasswordChangedEmailStreamListener;
import com.ferry.notification.webservice.email.streamtrim.EmailStreamTrimScheduler;
import com.ferry.notification.webservice.email.tenantregistration.TenantRegistrationEmailStreamListener;
import com.ferry.notification.webservice.staffnotification.assigned.StaffAssignedNotificationStreamListener;
import com.ferry.notification.webservice.staffnotification.exportfinished.OrderExportNotificationStreamListener;
import com.ferry.notification.webservice.staffnotification.promotionexportfinished.PromotionExportNotificationStreamListener;
import com.ferry.notification.webservice.staffnotification.stream.StaffNotificationPushSubscriber;
import com.ferry.notification.webservice.staffnotification.stream.StaffNotificationSseHub;
import com.ferry.notification.webservice.streamreclaim.NotificationStreamReclaimScheduler;
import com.ferry.utils.json.JsonManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.ConsumerStreamReadRequest;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamMessageListenerContainerOptions;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamReadRequest;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@Slf4j
@Configuration
public class NotificationStreamConfig{

	@Bean
	TenantRegistrationEmailStreamListener tenantRegistrationEmailStreamListener(TenantRegistrationEmailUseCase tenantRegistrationEmailUseCase,
	                                                                            JsonManager jsonManager,
	                                                                            StringRedisTemplate stringRedisTemplate,
	                                                                            @Value("${app.notification.stream.email.key}") String streamKeyPrefix,
	                                                                            @Value("${app.notification.stream.email.group}") String group){
		return new TenantRegistrationEmailStreamListener(tenantRegistrationEmailUseCase, jsonManager,
				stringRedisTemplate, streamKeyPrefix + EmailType.TENANT_REGISTRATION.name(), group);
	}

	@Bean
	ForgottenPasswordEmailStreamListener forgottenPasswordEmailStreamListener(ForgottenPasswordEmailUseCase forgottenPasswordEmailUseCase,
	                                                                          JsonManager jsonManager,
	                                                                          StringRedisTemplate stringRedisTemplate,
	                                                                          @Value("${app.notification.stream.email.key}") String streamKeyPrefix,
	                                                                          @Value("${app.notification.stream.email.group}") String group){
		return new ForgottenPasswordEmailStreamListener(forgottenPasswordEmailUseCase, jsonManager,
				stringRedisTemplate, streamKeyPrefix + EmailType.FORGOTTEN_PASSWORD.name(), group);
	}

	@Bean
	PasswordChangedEmailStreamListener passwordChangedEmailStreamListener(PasswordChangedEmailUseCase passwordChangedEmailUseCase,
	                                                                      JsonManager jsonManager,
	                                                                      StringRedisTemplate stringRedisTemplate,
	                                                                      @Value("${app.notification.stream.email.key}") String streamKeyPrefix,
	                                                                      @Value("${app.notification.stream.email.group}") String group){
		return new PasswordChangedEmailStreamListener(passwordChangedEmailUseCase, jsonManager,
				stringRedisTemplate, streamKeyPrefix + EmailType.PASSWORD_CHANGED.name(), group);
	}

	@Bean
	OrderCompletedEmailStreamListener orderCompletedEmailStreamListener(OrderCompletedEmailUseCase orderCompletedEmailUseCase,
	                                                                    JsonManager jsonManager,
	                                                                    StringRedisTemplate stringRedisTemplate,
	                                                                    @Value("${app.notification.stream.email.key}") String streamKeyPrefix,
	                                                                    @Value("${app.notification.stream.email.group}") String group){
		return new OrderCompletedEmailStreamListener(orderCompletedEmailUseCase, jsonManager,
				stringRedisTemplate, streamKeyPrefix + EmailType.ORDER_COMPLETED.name(), group);
	}

	@Bean(destroyMethod = "stop")
	StreamMessageListenerContainer<String, MapRecord<String, String, String>> emailListenerContainer(
			RedisConnectionFactory redisConnectionFactory, StringRedisTemplate stringRedisTemplate,
			TenantRegistrationEmailStreamListener tenantRegistrationEmailStreamListener,
			ForgottenPasswordEmailStreamListener forgottenPasswordEmailStreamListener,
			PasswordChangedEmailStreamListener passwordChangedEmailStreamListener,
			OrderCompletedEmailStreamListener orderCompletedEmailStreamListener,
			@Value("${app.notification.stream.email.key}") String streamKeyPrefix,
			@Value("${app.notification.stream.email.group}") String group,
			@Value("${app.notification.stream.email.consumer}") String consumer){
		List<String> streamKeys = List.of(streamKeyPrefix + EmailType.TENANT_REGISTRATION.name(),
				streamKeyPrefix + EmailType.FORGOTTEN_PASSWORD.name(),
				streamKeyPrefix + EmailType.PASSWORD_CHANGED.name(),
				streamKeyPrefix + EmailType.ORDER_COMPLETED.name());
		StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
				StreamMessageListenerContainerOptions.builder()
						.pollTimeout(Duration.ofSeconds(1))
						.executor(virtualThreadExecutor("notification-email-stream-"))
						.errorHandler(error -> handlePollError(error, stringRedisTemplate, streamKeys, group))
						.build();
		StreamMessageListenerContainer<String, MapRecord<String, String, String>> container =
				StreamMessageListenerContainer.create(redisConnectionFactory, options);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + EmailType.TENANT_REGISTRATION.name(), group,
				consumer, tenantRegistrationEmailStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + EmailType.FORGOTTEN_PASSWORD.name(), group,
				consumer, forgottenPasswordEmailStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + EmailType.PASSWORD_CHANGED.name(), group,
				consumer, passwordChangedEmailStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + EmailType.ORDER_COMPLETED.name(), group,
				consumer, orderCompletedEmailStreamListener);
		container.start();
		return container;
	}

	@Bean
	StaffAssignedNotificationStreamListener staffAssignedNotificationStreamListener(StaffAssignedNotificationUseCase staffAssignedNotificationUseCase,
	                                                                                JsonManager jsonManager,
	                                                                                StringRedisTemplate stringRedisTemplate,
	                                                                                @Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
	                                                                                @Value("${app.notification.stream.staff.group}") String group){
		return new StaffAssignedNotificationStreamListener(staffAssignedNotificationUseCase, jsonManager,
				stringRedisTemplate, streamKeyPrefix + StaffNotificationType.ORDER_STAFF_ASSIGNED.name(), group);
	}

	@Bean
	OrderExportNotificationStreamListener orderExportReadyNotificationStreamListener(OrderExportNotificationUseCase orderExportNotificationUseCase,
	                                                                                  JsonManager jsonManager,
	                                                                                  StringRedisTemplate stringRedisTemplate,
	                                                                                  @Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
	                                                                                  @Value("${app.notification.stream.staff.group}") String group){
		return new OrderExportNotificationStreamListener(orderExportNotificationUseCase, jsonManager,
				stringRedisTemplate, StaffNotificationType.ORDER_EXPORT_READY,
				streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_READY.name(), group);
	}

	@Bean
	OrderExportNotificationStreamListener orderExportFailedNotificationStreamListener(OrderExportNotificationUseCase orderExportNotificationUseCase,
	                                                                                   JsonManager jsonManager,
	                                                                                   StringRedisTemplate stringRedisTemplate,
	                                                                                   @Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
	                                                                                   @Value("${app.notification.stream.staff.group}") String group){
		return new OrderExportNotificationStreamListener(orderExportNotificationUseCase, jsonManager,
				stringRedisTemplate, StaffNotificationType.ORDER_EXPORT_FAILED,
				streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_FAILED.name(), group);
	}

	@Bean
	PromotionExportNotificationStreamListener promotionExportReadyNotificationStreamListener(PromotionExportNotificationUseCase promotionExportNotificationUseCase,
	                                                                                         JsonManager jsonManager,
	                                                                                         StringRedisTemplate stringRedisTemplate,
	                                                                                         @Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
	                                                                                         @Value("${app.notification.stream.staff.group}") String group){
		return new PromotionExportNotificationStreamListener(promotionExportNotificationUseCase, jsonManager,
				stringRedisTemplate, StaffNotificationType.PROMOTION_EXPORT_READY,
				streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_READY.name(), group);
	}

	@Bean
	PromotionExportNotificationStreamListener promotionExportFailedNotificationStreamListener(PromotionExportNotificationUseCase promotionExportNotificationUseCase,
	                                                                                          JsonManager jsonManager,
	                                                                                          StringRedisTemplate stringRedisTemplate,
	                                                                                          @Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
	                                                                                          @Value("${app.notification.stream.staff.group}") String group){
		return new PromotionExportNotificationStreamListener(promotionExportNotificationUseCase, jsonManager,
				stringRedisTemplate, StaffNotificationType.PROMOTION_EXPORT_FAILED,
				streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_FAILED.name(), group);
	}

	@Bean(destroyMethod = "stop")
	StreamMessageListenerContainer<String, MapRecord<String, String, String>> staffNotificationListenerContainer(
			RedisConnectionFactory redisConnectionFactory, StringRedisTemplate stringRedisTemplate,
			StaffAssignedNotificationStreamListener staffAssignedNotificationStreamListener,
			@Qualifier("orderExportReadyNotificationStreamListener")
			OrderExportNotificationStreamListener orderExportReadyNotificationStreamListener,
			@Qualifier("orderExportFailedNotificationStreamListener")
			OrderExportNotificationStreamListener orderExportFailedNotificationStreamListener,
			@Qualifier("promotionExportReadyNotificationStreamListener")
			PromotionExportNotificationStreamListener promotionExportReadyNotificationStreamListener,
			@Qualifier("promotionExportFailedNotificationStreamListener")
			PromotionExportNotificationStreamListener promotionExportFailedNotificationStreamListener,
			@Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
			@Value("${app.notification.stream.staff.group}") String group,
			@Value("${app.notification.stream.staff.consumer}") String consumer){
		List<String> streamKeys = List.of(streamKeyPrefix + StaffNotificationType.ORDER_STAFF_ASSIGNED.name(),
				streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_READY.name(),
				streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_FAILED.name(),
				streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_READY.name(),
				streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_FAILED.name());
		StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
				StreamMessageListenerContainerOptions.builder()
						.pollTimeout(Duration.ofSeconds(1))
						.executor(virtualThreadExecutor("notification-staff-stream-"))
						.errorHandler(error -> handlePollError(error, stringRedisTemplate, streamKeys, group))
						.build();
		StreamMessageListenerContainer<String, MapRecord<String, String, String>> container =
				StreamMessageListenerContainer.create(redisConnectionFactory, options);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + StaffNotificationType.ORDER_STAFF_ASSIGNED.name(),
				group, consumer, staffAssignedNotificationStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_READY.name(),
				group, consumer, orderExportReadyNotificationStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_FAILED.name(),
				group, consumer, orderExportFailedNotificationStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_READY.name(),
				group, consumer, promotionExportReadyNotificationStreamListener);
		subscribe(container, stringRedisTemplate, streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_FAILED.name(),
				group, consumer, promotionExportFailedNotificationStreamListener);
		container.start();
		return container;
	}

	@Bean
	NotificationStreamReclaimScheduler emailStreamReclaimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                               TenantRegistrationEmailStreamListener tenantRegistrationEmailStreamListener,
	                                                               ForgottenPasswordEmailStreamListener forgottenPasswordEmailStreamListener,
	                                                               PasswordChangedEmailStreamListener passwordChangedEmailStreamListener,
	                                                               OrderCompletedEmailStreamListener orderCompletedEmailStreamListener,
	                                                               @Value("${app.notification.stream.email.key}") String streamKeyPrefix,
	                                                               @Value("${app.notification.stream.email.group}") String group,
	                                                               @Value("${app.notification.stream.email.consumer}") String consumer,
	                                                               @Value("${app.notification.stream.reclaim.max-deliveries}") int maxDeliveries,
	                                                               @Value("${app.notification.stream.reclaim.min-idle}") Duration reclaimMinIdle,
	                                                               @Value("${app.notification.stream.reclaim.batch-size}") long reclaimBatchSize,
	                                                               @Value("${app.notification.stream.reclaim.consumer-max-idle}") Duration consumerMaxIdle){
		Map<String, StreamListener<String, MapRecord<String, String, String>>> listenersByStream = new LinkedHashMap<>();
		listenersByStream.put(streamKeyPrefix + EmailType.TENANT_REGISTRATION.name(),
				tenantRegistrationEmailStreamListener);
		listenersByStream.put(streamKeyPrefix + EmailType.FORGOTTEN_PASSWORD.name(),
				forgottenPasswordEmailStreamListener);
		listenersByStream.put(streamKeyPrefix + EmailType.PASSWORD_CHANGED.name(), passwordChangedEmailStreamListener);
		listenersByStream.put(streamKeyPrefix + EmailType.ORDER_COMPLETED.name(), orderCompletedEmailStreamListener);
		return new NotificationStreamReclaimScheduler(stringRedisTemplate, listenersByStream, group, consumer,
				maxDeliveries, reclaimMinIdle, reclaimBatchSize, consumerMaxIdle);
	}

	@Bean
	NotificationStreamReclaimScheduler staffNotificationStreamReclaimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                                           StaffAssignedNotificationStreamListener staffAssignedNotificationStreamListener,
	                                                                           @Qualifier("orderExportReadyNotificationStreamListener")
	                                                                           OrderExportNotificationStreamListener orderExportReadyNotificationStreamListener,
	                                                                           @Qualifier("orderExportFailedNotificationStreamListener")
	                                                                           OrderExportNotificationStreamListener orderExportFailedNotificationStreamListener,
	                                                                           @Qualifier("promotionExportReadyNotificationStreamListener")
	                                                                           PromotionExportNotificationStreamListener promotionExportReadyNotificationStreamListener,
	                                                                           @Qualifier("promotionExportFailedNotificationStreamListener")
	                                                                           PromotionExportNotificationStreamListener promotionExportFailedNotificationStreamListener,
	                                                                           @Value("${app.notification.stream.staff.key}") String streamKeyPrefix,
	                                                                           @Value("${app.notification.stream.staff.group}") String group,
	                                                                           @Value("${app.notification.stream.staff.consumer}") String consumer,
	                                                                           @Value("${app.notification.stream.reclaim.max-deliveries}") int maxDeliveries,
	                                                                           @Value("${app.notification.stream.reclaim.min-idle}") Duration reclaimMinIdle,
	                                                                           @Value("${app.notification.stream.reclaim.batch-size}") long reclaimBatchSize,
	                                                                           @Value("${app.notification.stream.reclaim.consumer-max-idle}") Duration consumerMaxIdle){
		Map<String, StreamListener<String, MapRecord<String, String, String>>> listenersByStream = new LinkedHashMap<>();
		listenersByStream.put(streamKeyPrefix + StaffNotificationType.ORDER_STAFF_ASSIGNED.name(),
				staffAssignedNotificationStreamListener);
		listenersByStream.put(streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_READY.name(),
				orderExportReadyNotificationStreamListener);
		listenersByStream.put(streamKeyPrefix + StaffNotificationType.ORDER_EXPORT_FAILED.name(),
				orderExportFailedNotificationStreamListener);
		listenersByStream.put(streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_READY.name(),
				promotionExportReadyNotificationStreamListener);
		listenersByStream.put(streamKeyPrefix + StaffNotificationType.PROMOTION_EXPORT_FAILED.name(),
				promotionExportFailedNotificationStreamListener);
		return new NotificationStreamReclaimScheduler(stringRedisTemplate, listenersByStream, group, consumer,
				maxDeliveries, reclaimMinIdle, reclaimBatchSize, consumerMaxIdle);
	}

	@Bean
	StaffNotificationPushSubscriber staffNotificationPushSubscriber(StaffNotificationSseHub staffNotificationSseHub,
	                                                                JsonManager jsonManager){
		return new StaffNotificationPushSubscriber(staffNotificationSseHub, jsonManager);
	}

	@Bean
	RedisMessageListenerContainer staffNotificationPushListenerContainer(RedisConnectionFactory redisConnectionFactory,
	                                                                     StaffNotificationPushSubscriber staffNotificationPushSubscriber,
	                                                                     @Value("${app.notification.push.channel}") String channel){
		RedisMessageListenerContainer container = new RedisMessageListenerContainer();
		container.setConnectionFactory(redisConnectionFactory);
		container.setTaskExecutor(virtualThreadExecutor("notification-staff-push-"));
		container.addMessageListener(staffNotificationPushSubscriber, new ChannelTopic(channel));
		return container;
	}

	private static SimpleAsyncTaskExecutor virtualThreadExecutor(String threadNamePrefix){
		SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor(threadNamePrefix);
		executor.setVirtualThreads(true);
		return executor;
	}

	private void subscribe(StreamMessageListenerContainer<String, MapRecord<String, String, String>> container,
	                       StringRedisTemplate stringRedisTemplate, String streamKey, String group, String consumer,
	                       StreamListener<String, MapRecord<String, String, String>> listener){
		createGroupIfAbsent(stringRedisTemplate, streamKey, group);
		ConsumerStreamReadRequest<String> readRequest = StreamReadRequest
						.builder(StreamOffset.create(streamKey, ReadOffset.lastConsumed()))
						.consumer(Consumer.from(group, consumer))
						.autoAcknowledge(false)
						.cancelOnError(_ -> false)
						.build();
		container.register(readRequest, listener);
	}

	private void handlePollError(Throwable error, StringRedisTemplate stringRedisTemplate, List<String> streamKeys,
	                             String group){
		if(error.getMessage() != null && error.getMessage().contains("NOGROUP")){
			log.atWarn().log(() -> "Consumer group missing, recreating: " + error.getMessage());
			streamKeys.forEach(streamKey -> createGroupIfAbsent(stringRedisTemplate, streamKey, group));
			return;
		}
		log.atWarn().log(() -> "Stream polling failed, will retry: " + error.getMessage());
	}

	private void createGroupIfAbsent(StringRedisTemplate stringRedisTemplate, String streamKey, String group){
		try{
			byte[] streamKeyBytes = RedisSerializer.string().serialize(streamKey);
			stringRedisTemplate.execute((RedisCallback<Object>) connection -> connection.streamCommands()
					.xGroupCreate(streamKeyBytes, group, ReadOffset.from("0"), true));
		}catch(RedisSystemException e){
			// consumer group already exists
		}
	}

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
						consumedStreams.stream().map(key -> key + NotificationStreamReclaimScheduler.DLQ_SUFFIX))
				.toList();
		EmailStreamTrimScheduler scheduler = new EmailStreamTrimScheduler(stringRedisTemplate, streamKeys, Duration.ofDays(retentionDays));
		Thread.startVirtualThread(scheduler::trimOldEntries);
		return scheduler;
	}

}

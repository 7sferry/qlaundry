package com.ferry.analytics.webservice.config;

import com.ferry.analytics.core.event.customer.CustomerEventUseCase;
import com.ferry.analytics.core.event.laundryservice.LaundryServiceEventUseCase;
import com.ferry.analytics.core.event.order.OrderEventUseCase;
import com.ferry.analytics.core.event.promotion.PromotionEventUseCase;
import com.ferry.analytics.core.event.staff.StaffEventUseCase;
import com.ferry.analytics.core.export.order.generate.OrderExportGenerateUseCase;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateUseCase;
import com.ferry.analytics.domain.event.AnalyticsAggregate;
import com.ferry.analytics.webservice.event.AnalyticsListener;
import com.ferry.analytics.webservice.event.AnalyticsStreamConstant;
import com.ferry.analytics.webservice.event.customer.CustomerEventAnalyticsListener;
import com.ferry.analytics.webservice.event.laundryservice.LaundryServiceEventAnalyticsListener;
import com.ferry.analytics.webservice.event.order.OrderEventAnalyticsListener;
import com.ferry.analytics.webservice.event.promotion.PromotionEventAnalyticsListener;
import com.ferry.analytics.webservice.event.staff.StaffEventAnalyticsListener;
import com.ferry.analytics.webservice.event.poll.AnalyticsStreamPoller;
import com.ferry.analytics.webservice.event.reclaim.AnalyticsPelReclaimScheduler;
import com.ferry.analytics.webservice.event.streamtrim.AnalyticsStreamTrimScheduler;
import com.ferry.analytics.webservice.export.order.generate.OrderExportStreamListener;
import com.ferry.analytics.webservice.export.promotion.generate.PromotionExportStreamListener;
import com.ferry.utils.json.JsonManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/************************
 * Made by [MR Ferry™]  *
 * on September 2026    *
 ************************/

@Configuration
public class AnalyticsStreamConfig{

	@Bean
	OrderEventAnalyticsListener orderEventStreamListener(OrderEventUseCase orderEventUseCase,
	                                                     JsonManager jsonManager,
	                                                     StringRedisTemplate stringRedisTemplate,
	                                                     @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                     @Value("${app.analytics.stream.event.group}") String group){
		return new OrderEventAnalyticsListener(orderEventUseCase, jsonManager, stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.ORDER.name(), group);
	}

	@Bean
	LaundryServiceEventAnalyticsListener laundryServiceEventStreamListener(LaundryServiceEventUseCase laundryServiceEventUseCase,
	                                                                       JsonManager jsonManager,
	                                                                       StringRedisTemplate stringRedisTemplate,
	                                                                       @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                                       @Value("${app.analytics.stream.event.group}") String group){
		return new LaundryServiceEventAnalyticsListener(laundryServiceEventUseCase, jsonManager, stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.LAUNDRY_SERVICE.name(), group);
	}

	@Bean
	StaffEventAnalyticsListener staffEventStreamListener(StaffEventUseCase staffEventUseCase,
	                                                     JsonManager jsonManager,
	                                                     StringRedisTemplate stringRedisTemplate,
	                                                     @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                     @Value("${app.analytics.stream.event.group}") String group){
		return new StaffEventAnalyticsListener(staffEventUseCase, jsonManager, stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.STAFF.name(), group);
	}

	@Bean
	CustomerEventAnalyticsListener customerEventStreamListener(CustomerEventUseCase customerEventUseCase,
	                                                           JsonManager jsonManager,
	                                                           StringRedisTemplate stringRedisTemplate,
	                                                           @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                           @Value("${app.analytics.stream.event.group}") String group){
		return new CustomerEventAnalyticsListener(customerEventUseCase, jsonManager, stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.CUSTOMER.name(), group);
	}

	@Bean
	PromotionEventAnalyticsListener promotionEventStreamListener(PromotionEventUseCase promotionEventUseCase,
	                                                             JsonManager jsonManager,
	                                                             StringRedisTemplate stringRedisTemplate,
	                                                             @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                             @Value("${app.analytics.stream.event.group}") String group){
		return new PromotionEventAnalyticsListener(promotionEventUseCase, jsonManager, stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.PROMOTION.name(), group);
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller staffEventStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                             StaffEventAnalyticsListener staffEventStreamListener,
	                                             @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                             @Value("${app.analytics.stream.event.group}") String group,
	                                             @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                             @Value("${app.analytics.stream.event.poll.batch-size}") int batchSize,
	                                             @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                             @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.STAFF.name(), group, consumer, staffEventStreamListener, batchSize,
				pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller customerEventStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                                CustomerEventAnalyticsListener customerEventStreamListener,
	                                                @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                @Value("${app.analytics.stream.event.group}") String group,
	                                                @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                @Value("${app.analytics.stream.event.poll.batch-size}") int batchSize,
	                                                @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                                @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.CUSTOMER.name(), group, consumer, customerEventStreamListener,
				batchSize, pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller promotionEventStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                                 PromotionEventAnalyticsListener promotionEventStreamListener,
	                                                 @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                 @Value("${app.analytics.stream.event.group}") String group,
	                                                 @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                 @Value("${app.analytics.stream.event.poll.batch-size}") int batchSize,
	                                                 @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                                 @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.PROMOTION.name(), group, consumer, promotionEventStreamListener,
				batchSize, pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller orderEventStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                             OrderEventAnalyticsListener orderEventStreamListener,
	                                             @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                             @Value("${app.analytics.stream.event.group}") String group,
	                                             @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                             @Value("${app.analytics.stream.event.poll.batch-size}") int batchSize,
	                                             @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                             @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.ORDER.name(), group, consumer, orderEventStreamListener, batchSize,
				pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller laundryServiceEventStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                                      LaundryServiceEventAnalyticsListener laundryServiceEventStreamListener,
	                                                      @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                      @Value("${app.analytics.stream.event.group}") String group,
	                                                      @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                      @Value("${app.analytics.stream.event.poll.batch-size}") int batchSize,
	                                                      @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                                      @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate,
				streamKeyPrefix + AnalyticsAggregate.LAUNDRY_SERVICE.name(), group, consumer,
				laundryServiceEventStreamListener, batchSize, pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean
	AnalyticsPelReclaimScheduler analyticsPelReclaimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                          OrderEventAnalyticsListener orderEventStreamListener,
	                                                          LaundryServiceEventAnalyticsListener laundryServiceEventStreamListener,
	                                                          StaffEventAnalyticsListener staffEventStreamListener,
	                                                          CustomerEventAnalyticsListener customerEventStreamListener,
	                                                          PromotionEventAnalyticsListener promotionEventStreamListener,
	                                                          @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                          @Value("${app.analytics.stream.event.group}") String group,
	                                                          @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                          @Value("${app.analytics.stream.event.reclaim.max-deliveries}") int maxDeliveries,
	                                                          @Value("${app.analytics.stream.event.reclaim.min-idle}") Duration reclaimMinIdle,
	                                                          @Value("${app.analytics.stream.event.reclaim.batch-size}") long reclaimBatchSize){
		Map<String, AnalyticsListener> listenersByStream = new LinkedHashMap<>();
		listenersByStream.put(streamKeyPrefix + AnalyticsAggregate.ORDER.name(), orderEventStreamListener);
		listenersByStream.put(streamKeyPrefix + AnalyticsAggregate.LAUNDRY_SERVICE.name(),
				laundryServiceEventStreamListener);
		listenersByStream.put(streamKeyPrefix + AnalyticsAggregate.STAFF.name(), staffEventStreamListener);
		listenersByStream.put(streamKeyPrefix + AnalyticsAggregate.CUSTOMER.name(), customerEventStreamListener);
		listenersByStream.put(streamKeyPrefix + AnalyticsAggregate.PROMOTION.name(), promotionEventStreamListener);
		return new AnalyticsPelReclaimScheduler(stringRedisTemplate, listenersByStream, group, consumer,
				maxDeliveries, reclaimMinIdle, reclaimBatchSize);
	}

	@Bean
	OrderExportStreamListener orderExportStreamListener(OrderExportGenerateUseCase orderExportGenerateUseCase,
	                                                    StringRedisTemplate stringRedisTemplate,
	                                                    @Value("${app.analytics.export.order.stream-key}") String streamKey,
	                                                    @Value("${app.analytics.stream.event.group}") String group){
		return new OrderExportStreamListener(orderExportGenerateUseCase, stringRedisTemplate, streamKey, group);
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller orderExportStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                              OrderExportStreamListener orderExportStreamListener,
	                                              @Value("${app.analytics.export.order.stream-key}") String streamKey,
	                                              @Value("${app.analytics.stream.event.group}") String group,
	                                              @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                              @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                              @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate, streamKey, group, consumer,
				orderExportStreamListener, 1, pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean
	AnalyticsPelReclaimScheduler orderExportPelReclaimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                            OrderExportStreamListener orderExportStreamListener,
	                                                            @Value("${app.analytics.export.order.stream-key}") String streamKey,
	                                                            @Value("${app.analytics.stream.event.group}") String group,
	                                                            @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                            @Value("${app.analytics.export.order.reclaim.max-deliveries}") int maxDeliveries,
	                                                            @Value("${app.analytics.export.order.reclaim.min-idle}") Duration reclaimMinIdle){
		return new AnalyticsPelReclaimScheduler(stringRedisTemplate, Map.of(streamKey, orderExportStreamListener),
				group, consumer, maxDeliveries, reclaimMinIdle, 10);
	}

	@Bean
	PromotionExportStreamListener promotionExportStreamListener(PromotionExportGenerateUseCase promotionExportGenerateUseCase,
	                                                            StringRedisTemplate stringRedisTemplate,
	                                                            @Value("${app.analytics.export.promotion.stream-key}") String streamKey,
	                                                            @Value("${app.analytics.stream.event.group}") String group){
		return new PromotionExportStreamListener(promotionExportGenerateUseCase, stringRedisTemplate, streamKey,
				group);
	}

	@Bean(destroyMethod = "stop")
	AnalyticsStreamPoller promotionExportStreamPoller(StringRedisTemplate stringRedisTemplate,
	                                                  PromotionExportStreamListener promotionExportStreamListener,
	                                                  @Value("${app.analytics.export.promotion.stream-key}") String streamKey,
	                                                  @Value("${app.analytics.stream.event.group}") String group,
	                                                  @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                  @Value("${app.analytics.stream.event.poll.timeout}") Duration pollTimeout,
	                                                  @Value("${app.analytics.stream.event.poll.shutdown-timeout}") Duration shutdownTimeout){
		AnalyticsStreamPoller poller = new AnalyticsStreamPoller(stringRedisTemplate, streamKey, group, consumer,
				promotionExportStreamListener, 1, pollTimeout, shutdownTimeout);
		poller.start();
		return poller;
	}

	@Bean
	AnalyticsPelReclaimScheduler promotionExportPelReclaimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                                PromotionExportStreamListener promotionExportStreamListener,
	                                                                @Value("${app.analytics.export.promotion.stream-key}") String streamKey,
	                                                                @Value("${app.analytics.stream.event.group}") String group,
	                                                                @Value("${app.analytics.stream.event.consumer}") String consumer,
	                                                                @Value("${app.analytics.export.promotion.reclaim.max-deliveries}") int maxDeliveries,
	                                                                @Value("${app.analytics.export.promotion.reclaim.min-idle}") Duration reclaimMinIdle){
		return new AnalyticsPelReclaimScheduler(stringRedisTemplate, Map.of(streamKey, promotionExportStreamListener),
				group, consumer, maxDeliveries, reclaimMinIdle, 10);
	}

	@Bean
	AnalyticsStreamTrimScheduler analyticsStreamTrimScheduler(StringRedisTemplate stringRedisTemplate,
	                                                          @Value("${app.analytics.stream.event.key}") String streamKeyPrefix,
	                                                          @Value("${app.analytics.export.order.stream-key}") String orderExportStreamKey,
	                                                          @Value("${app.analytics.export.promotion.stream-key}") String promotionExportStreamKey,
	                                                          @Value("${app.analytics.stream.event.retention-days}") long retentionDays){
		List<String> eventStreams = Stream.concat(Stream.of(AnalyticsAggregate.values())
						.map(aggregate -> streamKeyPrefix + aggregate.name()),
						Stream.of(orderExportStreamKey, promotionExportStreamKey))
				.toList();
		List<String> streamKeys = Stream.concat(eventStreams.stream(),
						eventStreams.stream().map(key -> key + AnalyticsStreamConstant.DLQ_SUFFIX))
				.toList();
		AnalyticsStreamTrimScheduler scheduler = new AnalyticsStreamTrimScheduler(stringRedisTemplate, streamKeys,
				Duration.ofDays(retentionDays));
		Thread.startVirtualThread(scheduler::trimOldEntries);
		return scheduler;
	}

}

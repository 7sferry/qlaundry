package com.ferry.order.toolsservice.config;

import com.ferry.order.core.analytics.sweep.DefaultOrderAnalyticsOutboxSweepUseCase;
import com.ferry.order.core.analytics.sweep.OrderAnalyticsOutboxSweepGateway;
import com.ferry.order.core.analytics.sweep.OrderAnalyticsOutboxSweepUseCase;
import com.ferry.order.core.email.sweep.DefaultOrderEmailOutboxSweepUseCase;
import com.ferry.order.core.email.sweep.OrderEmailOutboxSweepGateway;
import com.ferry.order.core.email.sweep.OrderEmailOutboxSweepUseCase;
import com.ferry.order.core.notification.sweep.DefaultOrderNotificationOutboxSweepUseCase;
import com.ferry.order.core.notification.sweep.OrderNotificationOutboxSweepGateway;
import com.ferry.order.core.notification.sweep.OrderNotificationOutboxSweepUseCase;
import com.ferry.order.core.order.create.OrderPromotionGateway;
import com.ferry.order.core.order.saga.DefaultOrderPromotionSagaSweepUseCase;
import com.ferry.order.core.order.saga.OrderPromotionSagaSweepGateway;
import com.ferry.order.core.order.saga.OrderPromotionSagaSweepUseCase;
import com.ferry.order.gateway.analytics.JpaOrderAnalyticsOutboxSweepGateway;
import com.ferry.order.gateway.analytics.OrderAnalyticsStreamWriter;
import com.ferry.order.gateway.analytics.repository.OrderAnalyticsEventJpaRepository;
import com.ferry.order.gateway.email.JpaOrderEmailOutboxSweepGateway;
import com.ferry.order.gateway.email.OrderEmailStreamWriter;
import com.ferry.order.gateway.email.repository.OrderEmailTriggerJpaRepository;
import com.ferry.order.gateway.notification.JpaOrderNotificationOutboxSweepGateway;
import com.ferry.order.gateway.notification.OrderNotificationStreamWriter;
import com.ferry.order.gateway.notification.repository.OrderNotificationEventJpaRepository;
import com.ferry.order.gateway.order.JpaOrderPromotionSagaSweepGateway;
import com.ferry.order.gateway.order.repository.OrderJpaRepository;
import com.ferry.order.gateway.order.repository.OrderPromotionSagaJpaRepository;
import com.ferry.order.gateway.promotion.HttpOrderPromotionGateway;
import com.ferry.order.toolsservice.OrderToolsProfile;
import com.ferry.order.toolsservice.analytics.sweep.OrderAnalyticsOutboxScheduler;
import com.ferry.order.toolsservice.email.sweep.OrderEmailOutboxScheduler;
import com.ferry.order.toolsservice.notification.sweep.OrderNotificationOutboxScheduler;
import com.ferry.order.toolsservice.order.saga.OrderPromotionSagaScheduler;
import com.ferry.promotion.client.PromotionServiceClient;
import com.ferry.utils.crypto.CryptoTool;
import com.ferry.utils.generator.IdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Configuration
@EnableScheduling
@Profile(OrderToolsProfile.SCHEDULERS)
public class OrderSchedulerConfig{

	@Bean
	OrderAnalyticsOutboxSweepGateway analyticsOutboxSweepGateway(OrderAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                             OrderAnalyticsStreamWriter analyticsStreamWriter,
	                                                             PlatformTransactionManager transactionManager){
		return new JpaOrderAnalyticsOutboxSweepGateway(analyticsEventJpaRepository, analyticsStreamWriter,
				transactionManager);
	}

	@Bean
	OrderAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase(OrderAnalyticsOutboxSweepGateway analyticsOutboxSweepGateway,
	                                                             @Value("${app.analytics.outbox.grace-period}") Duration gracePeriod,
	                                                             @Value("${app.analytics.outbox.sweep-batch-size}") int sweepBatchSize){
		return new DefaultOrderAnalyticsOutboxSweepUseCase(analyticsOutboxSweepGateway, gracePeriod, sweepBatchSize);
	}

	@Bean
	OrderAnalyticsOutboxScheduler analyticsOutboxScheduler(OrderAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase){
		OrderAnalyticsOutboxScheduler scheduler = new OrderAnalyticsOutboxScheduler(analyticsOutboxSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

	@Bean
	OrderNotificationOutboxSweepGateway notificationOutboxSweepGateway(OrderNotificationEventJpaRepository notificationEventJpaRepository,
	                                                                   OrderNotificationStreamWriter notificationStreamWriter,
	                                                                   PlatformTransactionManager transactionManager){
		return new JpaOrderNotificationOutboxSweepGateway(notificationEventJpaRepository, notificationStreamWriter,
				transactionManager);
	}

	@Bean
	OrderNotificationOutboxSweepUseCase notificationOutboxSweepUseCase(OrderNotificationOutboxSweepGateway notificationOutboxSweepGateway,
	                                                                   @Value("${app.notification.outbox.grace-period}") Duration gracePeriod,
	                                                                   @Value("${app.notification.outbox.sweep-batch-size}") int sweepBatchSize){
		return new DefaultOrderNotificationOutboxSweepUseCase(notificationOutboxSweepGateway, gracePeriod, sweepBatchSize);
	}

	@Bean
	OrderNotificationOutboxScheduler notificationOutboxScheduler(OrderNotificationOutboxSweepUseCase notificationOutboxSweepUseCase){
		OrderNotificationOutboxScheduler scheduler = new OrderNotificationOutboxScheduler(notificationOutboxSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

	@Bean
	OrderEmailOutboxSweepGateway emailOutboxSweepGateway(OrderEmailTriggerJpaRepository emailTriggerJpaRepository,
	                                                     OrderEmailStreamWriter emailStreamWriter,
	                                                     CryptoTool cryptoTool,
	                                                     PlatformTransactionManager transactionManager){
		return new JpaOrderEmailOutboxSweepGateway(emailTriggerJpaRepository, emailStreamWriter, cryptoTool,
				transactionManager);
	}

	@Bean
	OrderEmailOutboxSweepUseCase emailOutboxSweepUseCase(OrderEmailOutboxSweepGateway emailOutboxSweepGateway,
	                                                     @Value("${app.notification.email-outbox.grace-period}") Duration gracePeriod,
	                                                     @Value("${app.notification.email-outbox.sweep-batch-size}") int sweepBatchSize){
		return new DefaultOrderEmailOutboxSweepUseCase(emailOutboxSweepGateway, gracePeriod, sweepBatchSize);
	}

	@Bean
	OrderEmailOutboxScheduler emailOutboxScheduler(OrderEmailOutboxSweepUseCase emailOutboxSweepUseCase){
		OrderEmailOutboxScheduler scheduler = new OrderEmailOutboxScheduler(emailOutboxSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

	@Bean
	OrderPromotionGateway orderPromotionGateway(PromotionServiceClient promotionServiceClient,
	                                            OrderPromotionSagaJpaRepository orderPromotionSagaJpaRepository,
	                                            IdGenerator idGenerator,
	                                            PlatformTransactionManager transactionManager){
		return new HttpOrderPromotionGateway(promotionServiceClient, orderPromotionSagaJpaRepository, idGenerator, transactionManager);
	}

	@Bean
	OrderPromotionSagaSweepGateway orderPromotionSagaSweepGateway(
			OrderPromotionSagaJpaRepository orderPromotionSagaJpaRepository,
			OrderJpaRepository orderJpaRepository,
			PlatformTransactionManager transactionManager){
		return new JpaOrderPromotionSagaSweepGateway(orderPromotionSagaJpaRepository,
				orderJpaRepository, transactionManager);
	}

	@Bean
	OrderPromotionSagaSweepUseCase orderPromotionSagaSweepUseCase(
			OrderPromotionSagaSweepGateway orderPromotionSagaSweepGateway,
			OrderPromotionGateway promotionGateway,
			@Value("${app.promotion.saga.grace-period}") Duration gracePeriod,
			@Value("${app.promotion.saga.sweep-batch-size}") int sweepBatchSize){
		return new DefaultOrderPromotionSagaSweepUseCase(orderPromotionSagaSweepGateway, promotionGateway,
				gracePeriod, sweepBatchSize);
	}

	@Bean
	OrderPromotionSagaScheduler orderPromotionSagaScheduler(OrderPromotionSagaSweepUseCase orderPromotionSagaSweepUseCase){
		OrderPromotionSagaScheduler scheduler = new OrderPromotionSagaScheduler(orderPromotionSagaSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

}

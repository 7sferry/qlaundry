package com.ferry.promotion.toolsservice.config;

import com.ferry.promotion.core.analytics.sweep.DefaultPromotionAnalyticsOutboxSweepUseCase;
import com.ferry.promotion.core.analytics.sweep.PromotionAnalyticsOutboxSweepGateway;
import com.ferry.promotion.core.analytics.sweep.PromotionAnalyticsOutboxSweepUseCase;
import com.ferry.promotion.gateway.analytics.JpaPromotionAnalyticsOutboxSweepGateway;
import com.ferry.promotion.gateway.analytics.PromotionAnalyticsStreamWriter;
import com.ferry.promotion.gateway.analytics.repository.PromotionAnalyticsEventJpaRepository;
import com.ferry.promotion.toolsservice.PromotionToolsProfile;
import com.ferry.promotion.toolsservice.analytics.sweep.PromotionAnalyticsOutboxScheduler;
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
@Profile(PromotionToolsProfile.SCHEDULERS)
public class PromotionSchedulerConfig{

	@Bean
	PromotionAnalyticsOutboxSweepGateway analyticsOutboxSweepGateway(PromotionAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                                 PromotionAnalyticsStreamWriter analyticsStreamWriter,
	                                                                 PlatformTransactionManager transactionManager){
		return new JpaPromotionAnalyticsOutboxSweepGateway(analyticsEventJpaRepository, analyticsStreamWriter,
				transactionManager);
	}

	@Bean
	PromotionAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase(PromotionAnalyticsOutboxSweepGateway analyticsOutboxSweepGateway,
	                                                                 @Value("${app.analytics.outbox.grace-period}") Duration gracePeriod,
	                                                                 @Value("${app.analytics.outbox.sweep-batch-size}") int sweepBatchSize){
		return new DefaultPromotionAnalyticsOutboxSweepUseCase(analyticsOutboxSweepGateway, gracePeriod, sweepBatchSize);
	}

	@Bean
	PromotionAnalyticsOutboxScheduler analyticsOutboxScheduler(PromotionAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase){
		PromotionAnalyticsOutboxScheduler scheduler = new PromotionAnalyticsOutboxScheduler(analyticsOutboxSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

}

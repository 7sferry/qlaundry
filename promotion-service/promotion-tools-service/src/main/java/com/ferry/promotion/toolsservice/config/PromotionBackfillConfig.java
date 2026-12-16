package com.ferry.promotion.toolsservice.config;

import com.ferry.promotion.core.analytics.PromotionAnalyticsPublisher;
import com.ferry.promotion.core.analytics.backfill.DefaultPromotionAnalyticsBackfillUseCase;
import com.ferry.promotion.core.analytics.backfill.PromotionAnalyticsBackfillGateway;
import com.ferry.promotion.core.analytics.backfill.PromotionAnalyticsBackfillRequest;
import com.ferry.promotion.core.analytics.backfill.PromotionAnalyticsBackfillResponse;
import com.ferry.promotion.core.analytics.backfill.PromotionAnalyticsBackfillUseCase;
import com.ferry.promotion.gateway.analytics.JpaPromotionAnalyticsBackfillGateway;
import com.ferry.promotion.gateway.promotion.repository.PromotionJpaRepository;
import com.ferry.promotion.toolsservice.PromotionToolsProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@Configuration
public class PromotionBackfillConfig{

	@Bean
	@Profile(PromotionToolsProfile.ANALYTICS_BACKFILL)
	PromotionAnalyticsBackfillGateway analyticsBackfillGateway(PromotionJpaRepository promotionJpaRepository){
		return new JpaPromotionAnalyticsBackfillGateway(promotionJpaRepository);
	}

	@Bean
	@Profile(PromotionToolsProfile.ANALYTICS_BACKFILL)
	PromotionAnalyticsBackfillUseCase analyticsBackfillUseCase(PromotionAnalyticsBackfillGateway analyticsBackfillGateway,
	                                                           PromotionAnalyticsPublisher promotionAnalyticsPublisher,
	                                                           @Value("${app.analytics.outbox.backfill-batch-size}") int backfillBatchSize){
		return new DefaultPromotionAnalyticsBackfillUseCase(analyticsBackfillGateway, promotionAnalyticsPublisher,
				backfillBatchSize);
	}

	@Bean
	@Profile(PromotionToolsProfile.ANALYTICS_BACKFILL)
	ApplicationRunner analyticsBackfillRunner(PromotionAnalyticsBackfillUseCase analyticsBackfillUseCase,
	                                          @Value("${app.analytics.backfill.tenant-id:}") String tenantId){
		return _ -> {
			PromotionAnalyticsBackfillResponse response = analyticsBackfillUseCase.execute(new PromotionAnalyticsBackfillRequest(tenantId));
			log.atInfo().log(() -> "Analytics backfill done: " + response.promotions() + " promotion(s) published");
		};
	}

}

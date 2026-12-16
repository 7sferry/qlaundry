package com.ferry.order.toolsservice.config;

import com.ferry.order.core.analytics.OrderAnalyticsPublisher;
import com.ferry.order.core.analytics.backfill.*;
import com.ferry.order.gateway.analytics.JpaOrderAnalyticsBackfillGateway;
import com.ferry.order.gateway.order.repository.OrderItemJpaRepository;
import com.ferry.order.gateway.order.repository.OrderJpaRepository;
import com.ferry.order.gateway.order.repository.OrderPromotionJpaRepository;
import com.ferry.order.gateway.service.repository.LaundryServiceJpaRepository;
import com.ferry.order.toolsservice.OrderToolsProfile;
import com.ferry.utils.crypto.CryptoTool;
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
public class OrderBackfillConfig{

	@Bean
	@Profile(OrderToolsProfile.ANALYTICS_BACKFILL)
	OrderAnalyticsBackfillGateway analyticsBackfillGateway(OrderJpaRepository orderJpaRepository,
	                                                       OrderItemJpaRepository orderItemJpaRepository,
	                                                       OrderPromotionJpaRepository orderPromotionJpaRepository,
	                                                       LaundryServiceJpaRepository laundryServiceJpaRepository,
	                                                       CryptoTool cryptoTool){
		return new JpaOrderAnalyticsBackfillGateway(orderJpaRepository, orderItemJpaRepository, orderPromotionJpaRepository,
				laundryServiceJpaRepository, cryptoTool);
	}

	@Bean
	@Profile(OrderToolsProfile.ANALYTICS_BACKFILL)
	OrderAnalyticsBackfillUseCase analyticsBackfillUseCase(OrderAnalyticsBackfillGateway analyticsBackfillGateway,
	                                                       OrderAnalyticsPublisher analyticsEventPublisher,
	                                                       @Value("${app.analytics.outbox.backfill-batch-size}") int backfillBatchSize){
		return new DefaultOrderAnalyticsBackfillUseCase(analyticsBackfillGateway, analyticsEventPublisher, backfillBatchSize);
	}

	@Bean
	@Profile(OrderToolsProfile.ANALYTICS_BACKFILL)
	ApplicationRunner analyticsBackfillRunner(OrderAnalyticsBackfillUseCase analyticsBackfillUseCase,
	                                          @Value("${app.analytics.backfill.tenant-id:}") String tenantId){
		return _ -> {
			OrderAnalyticsBackfillResponse response = analyticsBackfillUseCase.execute(new OrderAnalyticsBackfillRequest(tenantId));
			log.atInfo().log(() -> "Analytics backfill done: " + response.services() + " laundry service(s), " +
					response.orders() + " order(s) published");
		};
	}

}

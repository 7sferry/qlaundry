package com.ferry.promotion.toolsservice.config;

import com.ferry.promotion.core.analytics.PromotionAnalyticsPublisher;
import com.ferry.promotion.gateway.analytics.DefaultPromotionAnalyticsStreamWriter;
import com.ferry.promotion.gateway.analytics.PromotionAnalyticsStreamWriter;
import com.ferry.promotion.gateway.analytics.RedisPromotionAnalyticsPublisher;
import com.ferry.promotion.gateway.analytics.repository.PromotionAnalyticsEventJpaRepository;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.generator.UlidGenerator;
import com.ferry.utils.json.DefaultJsonManager;
import com.ferry.utils.json.JsonManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import tools.jackson.databind.ObjectMapper;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Configuration
public class PromotionToolsConfig{

	@Bean
	IdGenerator idGenerator(){
		return new UlidGenerator();
	}

	@Bean
	JsonManager jsonManager(ObjectMapper objectMapper){
		return new DefaultJsonManager(objectMapper);
	}

	@Bean
	PromotionAnalyticsStreamWriter analyticsStreamWriter(StringRedisTemplate stringRedisTemplate,
	                                                     PromotionAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                     PlatformTransactionManager transactionManager,
	                                                     @Value("${app.analytics.stream.event.key}") String streamKeyPrefix){
		return new DefaultPromotionAnalyticsStreamWriter(stringRedisTemplate, analyticsEventJpaRepository,
				transactionManager, streamKeyPrefix);
	}

	@Bean
	PromotionAnalyticsPublisher promotionAnalyticsPublisher(PromotionAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                        PromotionAnalyticsStreamWriter analyticsStreamWriter,
	                                                        IdGenerator idGenerator,
	                                                        JsonManager jsonManager,
	                                                        PlatformTransactionManager transactionManager){
		return new RedisPromotionAnalyticsPublisher(analyticsEventJpaRepository, analyticsStreamWriter, idGenerator,
				jsonManager, transactionManager);
	}

}

package com.ferry.order.toolsservice.config;

import com.ferry.order.core.analytics.OrderAnalyticsPublisher;
import com.ferry.order.gateway.analytics.DefaultOrderAnalyticsStreamWriter;
import com.ferry.order.gateway.analytics.OrderAnalyticsStreamWriter;
import com.ferry.order.gateway.analytics.RedisOrderAnalyticsPublisher;
import com.ferry.order.gateway.analytics.repository.OrderAnalyticsEventJpaRepository;
import com.ferry.order.gateway.email.DefaultOrderEmailStreamWriter;
import com.ferry.order.gateway.email.OrderEmailStreamWriter;
import com.ferry.order.gateway.email.repository.OrderEmailTriggerJpaRepository;
import com.ferry.order.gateway.notification.DefaultOrderNotificationStreamWriter;
import com.ferry.order.gateway.notification.OrderNotificationStreamWriter;
import com.ferry.order.gateway.notification.repository.OrderNotificationEventJpaRepository;
import com.ferry.utils.crypto.AesGcmCryptoTool;
import com.ferry.utils.crypto.CryptoKeyConfig;
import com.ferry.utils.crypto.CryptoTool;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.generator.UlidGenerator;
import com.ferry.utils.json.DefaultJsonManager;
import com.ferry.utils.json.JsonManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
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
@EnableConfigurationProperties(CryptoKeysProperties.class)
public class OrderToolsConfig{

	@Bean
	IdGenerator idGenerator(){
		return new UlidGenerator();
	}

	@Bean
	JsonManager jsonManager(ObjectMapper objectMapper){
		return new DefaultJsonManager(objectMapper);
	}

	@Bean
	CryptoTool cryptoTool(CryptoKeysProperties cryptoKeysProperties){
		return new AesGcmCryptoTool(CryptoKeyConfig.of(cryptoKeysProperties.activeKeyId(),
				cryptoKeysProperties.keys(), cryptoKeysProperties.blindIndexKey(),
				cryptoKeysProperties.allowPlaintextRead()));
	}

	@Bean
	OrderAnalyticsStreamWriter analyticsStreamWriter(StringRedisTemplate stringRedisTemplate,
	                                                 OrderAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                 PlatformTransactionManager transactionManager,
	                                                 @Value("${app.analytics.stream.event.key}") String streamKeyPrefix){
		return new DefaultOrderAnalyticsStreamWriter(stringRedisTemplate, analyticsEventJpaRepository,
				transactionManager, streamKeyPrefix);
	}

	@Bean
	OrderAnalyticsPublisher analyticsEventPublisher(OrderAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                OrderAnalyticsStreamWriter analyticsStreamWriter,
	                                                IdGenerator idGenerator,
	                                                JsonManager jsonManager,
	                                                PlatformTransactionManager transactionManager){
		return new RedisOrderAnalyticsPublisher(analyticsEventJpaRepository, analyticsStreamWriter, idGenerator,
				jsonManager, transactionManager);
	}

	@Bean
	OrderNotificationStreamWriter notificationStreamWriter(StringRedisTemplate stringRedisTemplate,
	                                                       OrderNotificationEventJpaRepository notificationEventJpaRepository,
	                                                       PlatformTransactionManager transactionManager,
	                                                       @Value("${app.notification.stream.staff.key}") String streamKeyPrefix){
		return new DefaultOrderNotificationStreamWriter(stringRedisTemplate, notificationEventJpaRepository,
				transactionManager, streamKeyPrefix);
	}

	@Bean
	OrderEmailStreamWriter emailStreamWriter(StringRedisTemplate stringRedisTemplate,
	                                         OrderEmailTriggerJpaRepository emailTriggerJpaRepository,
	                                         PlatformTransactionManager transactionManager,
	                                         @Value("${app.notification.stream.email.key}") String streamKeyPrefix){
		return new DefaultOrderEmailStreamWriter(stringRedisTemplate, emailTriggerJpaRepository, transactionManager,
				streamKeyPrefix);
	}

}

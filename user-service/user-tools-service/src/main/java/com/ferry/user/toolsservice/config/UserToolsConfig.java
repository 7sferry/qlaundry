package com.ferry.user.toolsservice.config;

import com.ferry.user.core.analytics.UserAnalyticsPublisher;
import com.ferry.user.core.tools.CryptoConstant;
import com.ferry.user.gateway.analytics.DefaultUserAnalyticsStreamWriter;
import com.ferry.user.gateway.analytics.RedisUserAnalyticsPublisher;
import com.ferry.user.gateway.analytics.UserAnalyticsStreamWriter;
import com.ferry.user.gateway.analytics.repository.UserAnalyticsEventJpaRepository;
import com.ferry.utils.cache.CacheHandler;
import com.ferry.utils.cache.DefaultCacheHandler;
import com.ferry.utils.crypto.AesGcmCryptoTool;
import com.ferry.utils.crypto.CryptoKeyConfig;
import com.ferry.utils.crypto.CryptoTool;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.generator.UlidGenerator;
import com.ferry.utils.json.DefaultJsonManager;
import com.ferry.utils.json.JsonManager;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@Configuration
@EnableConfigurationProperties(CryptoKeysProperties.class)
public class UserToolsConfig{

	@Bean
	IdGenerator idGenerator(){
		return new UlidGenerator();
	}

	@Bean
	JsonManager jsonManager(ObjectMapper objectMapper){
		return new DefaultJsonManager(objectMapper);
	}

	@Bean
	CacheHandler cacheHandler(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper){
		return new DefaultCacheHandler(stringRedisTemplate, objectMapper);
	}

	@Bean
	CryptoTool cryptoTool(CryptoKeysProperties cryptoKeysProperties, CacheHandler cacheHandler){
		CryptoKeyConfig keyConfig = CryptoKeyConfig.of(cryptoKeysProperties.activeKeyId(),
				cryptoKeysProperties.keys(), cryptoKeysProperties.blindIndexKey(),
				cryptoKeysProperties.allowPlaintextRead());
		return new AesGcmCryptoTool(keyConfig, () -> {
			try{
				return cacheHandler.get(CryptoConstant.ACTIVE_KEY_ID_KEY).orElse(null);
			}catch(RuntimeException e){
				log.warn("Failed to read {} from cache, falling back to the configured active key id",
						CryptoConstant.ACTIVE_KEY_ID_KEY, e);
				return null;
			}
		});
	}

	@Bean
	UserAnalyticsStreamWriter analyticsStreamWriter(StringRedisTemplate stringRedisTemplate,
	                                                UserAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                PlatformTransactionManager transactionManager,
	                                                @Value("${app.analytics.stream.event.key}") String streamKeyPrefix){
		return new DefaultUserAnalyticsStreamWriter(stringRedisTemplate, analyticsEventJpaRepository,
				transactionManager, streamKeyPrefix);
	}

	@Bean
	UserAnalyticsPublisher userAnalyticsPublisher(UserAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                              UserAnalyticsStreamWriter analyticsStreamWriter,
	                                              IdGenerator idGenerator,
	                                              JsonManager jsonManager,
	                                              PlatformTransactionManager transactionManager){
		return new RedisUserAnalyticsPublisher(analyticsEventJpaRepository, analyticsStreamWriter, idGenerator,
				jsonManager, transactionManager);
	}

}

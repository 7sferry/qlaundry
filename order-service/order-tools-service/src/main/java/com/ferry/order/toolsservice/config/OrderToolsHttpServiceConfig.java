package com.ferry.order.toolsservice.config;

import com.ferry.promotion.client.PromotionServiceClient;
import com.ferry.utils.httpclient.InternalServiceClientConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.ImportHttpServices;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Configuration
@ImportHttpServices(group = OrderToolsHttpServiceConfig.PROMOTION_SERVICE_GROUP, types = PromotionServiceClient.class,
		clientType = HttpServiceGroup.ClientType.REST_CLIENT)
public class OrderToolsHttpServiceConfig{

	static final String PROMOTION_SERVICE_GROUP = "promotion-service";

	@Bean
	RestClientHttpServiceGroupConfigurer internalServiceClientConfigurer(){
		return new InternalServiceClientConfigurer(PROMOTION_SERVICE_GROUP);
	}

}

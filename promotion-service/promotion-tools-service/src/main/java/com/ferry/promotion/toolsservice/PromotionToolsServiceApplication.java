package com.ferry.promotion.toolsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@SpringBootApplication
@EntityScan("com.ferry.promotion.gateway")
@EnableJpaRepositories("com.ferry.promotion.gateway")
public class PromotionToolsServiceApplication{

	static void main(String[] args){
		ConfigurableApplicationContext context = SpringApplication.run(PromotionToolsServiceApplication.class, args);
		if(PromotionToolsProfile.isOneShot(context.getEnvironment().getActiveProfiles())){
			System.exit(SpringApplication.exit(context));
		}
	}

}

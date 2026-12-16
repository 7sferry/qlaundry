package com.ferry.order.toolsservice;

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
@EntityScan("com.ferry.order.gateway")
@EnableJpaRepositories("com.ferry.order.gateway")
public class OrderToolsServiceApplication{

	static void main(String[] args){
		ConfigurableApplicationContext context = SpringApplication.run(OrderToolsServiceApplication.class, args);
		if(OrderToolsProfile.isOneShot(context.getEnvironment().getActiveProfiles())){
			System.exit(SpringApplication.exit(context));
		}
	}

}

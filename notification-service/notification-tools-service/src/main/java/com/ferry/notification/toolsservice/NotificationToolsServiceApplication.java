package com.ferry.notification.toolsservice;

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
@EntityScan("com.ferry.notification.gateway")
@EnableJpaRepositories("com.ferry.notification.gateway")
public class NotificationToolsServiceApplication{

	static void main(String[] args){
		ConfigurableApplicationContext context = SpringApplication.run(NotificationToolsServiceApplication.class, args);
		if(NotificationToolsProfile.isOneShot(context.getEnvironment().getActiveProfiles())){
			System.exit(SpringApplication.exit(context));
		}
	}

}

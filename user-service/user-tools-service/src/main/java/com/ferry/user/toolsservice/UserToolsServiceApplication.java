package com.ferry.user.toolsservice;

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
@EntityScan("com.ferry.user.gateway")
@EnableJpaRepositories("com.ferry.user.gateway")
public class UserToolsServiceApplication{

	static void main(String[] args){
		ConfigurableApplicationContext context = SpringApplication.run(UserToolsServiceApplication.class, args);
		if(UserToolsProfile.isOneShot(context.getEnvironment().getActiveProfiles())){
			System.exit(SpringApplication.exit(context));
		}
	}

}

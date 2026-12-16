package com.ferry.notification.toolsservice.config;

import com.ferry.notification.gateway.email.entity.EmailNotificationJpa;
import com.ferry.notification.gateway.email.repository.EmailNotificationJpaRepository;
import com.ferry.notification.toolsservice.NotificationToolsProfile;
import com.ferry.utils.crypto.CryptoTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
@Configuration
public class NotificationBackfillConfig{

	@Bean
	@Profile(NotificationToolsProfile.CRYPTO_BACKFILL)
	ApplicationRunner cryptoBackfillRunner(EmailNotificationJpaRepository emailNotificationJpaRepository,
	                                       CryptoTool cryptoTool){
		return _ -> {
			List<EmailNotificationJpa> notifications = emailNotificationJpaRepository.findAll();
			notifications.forEach(entity -> entity.backfill(cryptoTool));
			emailNotificationJpaRepository.saveAll(notifications);
			log.atInfo().log(() -> "Crypto backfill done: " + notifications.size() + " email notifications");
		};
	}

}

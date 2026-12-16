package com.ferry.user.toolsservice.config;

import com.ferry.user.core.analytics.UserAnalyticsPublisher;
import com.ferry.user.core.analytics.backfill.*;
import com.ferry.user.gateway.analytics.JpaUserAnalyticsBackfillGateway;
import com.ferry.user.gateway.customer.repository.CustomerJpaRepository;
import com.ferry.user.gateway.notification.entity.EmailTriggerJpa;
import com.ferry.user.gateway.notification.repository.EmailTriggerJpaRepository;
import com.ferry.user.gateway.staff.entity.StaffAddressJpa;
import com.ferry.user.gateway.staff.entity.StaffEmailJpa;
import com.ferry.user.gateway.staff.entity.StaffPhoneJpa;
import com.ferry.user.gateway.staff.repository.StaffAddressJpaRepository;
import com.ferry.user.gateway.staff.repository.StaffEmailJpaRepository;
import com.ferry.user.gateway.staff.repository.StaffJpaRepository;
import com.ferry.user.gateway.staff.repository.StaffPhoneJpaRepository;
import com.ferry.user.toolsservice.UserToolsProfile;
import com.ferry.utils.crypto.CryptoTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
public class UserBackfillConfig{

	@Bean
	@Profile(UserToolsProfile.ANALYTICS_BACKFILL)
	UserAnalyticsBackfillGateway analyticsBackfillGateway(StaffJpaRepository staffJpaRepository,
	                                                      CustomerJpaRepository customerJpaRepository){
		return new JpaUserAnalyticsBackfillGateway(staffJpaRepository, customerJpaRepository);
	}

	@Bean
	@Profile(UserToolsProfile.ANALYTICS_BACKFILL)
	UserAnalyticsBackfillUseCase analyticsBackfillUseCase(UserAnalyticsBackfillGateway analyticsBackfillGateway,
	                                                      UserAnalyticsPublisher userAnalyticsPublisher,
	                                                      @Value("${app.analytics.outbox.backfill-batch-size}") int backfillBatchSize){
		return new DefaultUserAnalyticsBackfillUseCase(analyticsBackfillGateway, userAnalyticsPublisher,
				backfillBatchSize);
	}

	@Bean
	@Profile(UserToolsProfile.ANALYTICS_BACKFILL)
	ApplicationRunner analyticsBackfillRunner(UserAnalyticsBackfillUseCase analyticsBackfillUseCase,
	                                          @Value("${app.analytics.backfill.tenant-id:}") String tenantId){
		return _ -> {
			UserAnalyticsBackfillResponse response = analyticsBackfillUseCase.execute(new UserAnalyticsBackfillRequest(tenantId));
			log.atInfo().log(() -> "Analytics backfill done: " + response.staffs() + " staff, " + response.customers() +
					" customer(s) published");
		};
	}

	@Bean
	@Profile(UserToolsProfile.CRYPTO_BACKFILL)
	ApplicationRunner cryptoBackfillRunner(StaffEmailJpaRepository staffEmailJpaRepository,
	                                       StaffPhoneJpaRepository staffPhoneJpaRepository,
	                                       StaffAddressJpaRepository staffAddressJpaRepository,
	                                       EmailTriggerJpaRepository emailTriggerJpaRepository,
	                                       CryptoTool cryptoTool){
		return _ -> {
			List<StaffEmailJpa> emails = staffEmailJpaRepository.findAll();
			emails.forEach(entity -> entity.backfill(cryptoTool));
			staffEmailJpaRepository.saveAll(emails);
			List<StaffPhoneJpa> phones = staffPhoneJpaRepository.findAll();
			phones.forEach(entity -> entity.backfill(cryptoTool));
			staffPhoneJpaRepository.saveAll(phones);
			List<StaffAddressJpa> addresses = staffAddressJpaRepository.findAll();
			addresses.forEach(entity -> entity.backfill(cryptoTool));
			staffAddressJpaRepository.saveAll(addresses);
			List<EmailTriggerJpa> triggers = emailTriggerJpaRepository.findAll();
			triggers.forEach(entity -> entity.backfill(cryptoTool));
			emailTriggerJpaRepository.saveAll(triggers);
			log.atInfo().log(() -> "Crypto backfill done: " + emails.size() + " staff emails, " + phones.size() +
					" staff phones, " + addresses.size() + " staff addresses, " + triggers.size() + " email triggers");
		};
	}

}

package com.ferry.user.toolsservice.config;

import com.ferry.user.core.analytics.sweep.DefaultUserAnalyticsOutboxSweepUseCase;
import com.ferry.user.core.analytics.sweep.UserAnalyticsOutboxSweepGateway;
import com.ferry.user.core.analytics.sweep.UserAnalyticsOutboxSweepUseCase;
import com.ferry.user.core.tenant.expiration.DefaultTenantExpirationUseCase;
import com.ferry.user.core.tenant.expiration.TenantExpirationGateway;
import com.ferry.user.core.tenant.expiration.TenantExpirationUseCase;
import com.ferry.user.gateway.analytics.JpaUserAnalyticsOutboxSweepGateway;
import com.ferry.user.gateway.analytics.UserAnalyticsStreamWriter;
import com.ferry.user.gateway.analytics.repository.UserAnalyticsEventJpaRepository;
import com.ferry.user.gateway.staff.repository.StaffJpaRepository;
import com.ferry.user.gateway.tenant.JpaTenantExpirationGateway;
import com.ferry.user.gateway.tenant.repository.TenantJpaRepository;
import com.ferry.user.toolsservice.UserToolsProfile;
import com.ferry.user.toolsservice.analytics.sweep.UserAnalyticsOutboxScheduler;
import com.ferry.user.toolsservice.tenant.expiration.TenantExpirationScheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Configuration
@EnableScheduling
@Profile(UserToolsProfile.SCHEDULERS)
public class UserSchedulerConfig{

	@Bean
	UserAnalyticsOutboxSweepGateway analyticsOutboxSweepGateway(UserAnalyticsEventJpaRepository analyticsEventJpaRepository,
	                                                            UserAnalyticsStreamWriter analyticsStreamWriter,
	                                                            PlatformTransactionManager transactionManager){
		return new JpaUserAnalyticsOutboxSweepGateway(analyticsEventJpaRepository, analyticsStreamWriter,
				transactionManager);
	}

	@Bean
	UserAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase(UserAnalyticsOutboxSweepGateway analyticsOutboxSweepGateway,
	                                                            @Value("${app.analytics.outbox.grace-period}") Duration gracePeriod,
	                                                            @Value("${app.analytics.outbox.sweep-batch-size}") int sweepBatchSize){
		return new DefaultUserAnalyticsOutboxSweepUseCase(analyticsOutboxSweepGateway, gracePeriod, sweepBatchSize);
	}

	@Bean
	UserAnalyticsOutboxScheduler analyticsOutboxScheduler(UserAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase){
		UserAnalyticsOutboxScheduler scheduler = new UserAnalyticsOutboxScheduler(analyticsOutboxSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

	@Bean
	TenantExpirationGateway tenantExpirationGateway(TenantJpaRepository tenantJpaRepository,
	                                                StaffJpaRepository staffJpaRepository,
	                                                PlatformTransactionManager transactionManager){
		return new JpaTenantExpirationGateway(tenantJpaRepository, staffJpaRepository, transactionManager);
	}

	@Bean
	TenantExpirationUseCase tenantExpirationUseCase(TenantExpirationGateway tenantExpirationGateway,
	                                                @Value("${app.tenant.expiration.pending-expiry}") Duration pendingExpiryDuration){
		return new DefaultTenantExpirationUseCase(tenantExpirationGateway, pendingExpiryDuration);
	}

	@Bean
	TenantExpirationScheduler tenantExpirationScheduler(TenantExpirationUseCase tenantExpirationUseCase){
		TenantExpirationScheduler scheduler = new TenantExpirationScheduler(tenantExpirationUseCase);
		Thread.startVirtualThread(scheduler::expirePendingTenants);
		return scheduler;
	}

}

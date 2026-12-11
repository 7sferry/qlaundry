package com.ferry.notification.webservice.config;

import com.ferry.notification.core.email.forgottenpassword.DefaultForgottenPasswordEmailUseCase;
import com.ferry.notification.core.email.forgottenpassword.ForgottenPasswordEmailComposer;
import com.ferry.notification.core.email.forgottenpassword.ForgottenPasswordEmailUseCase;
import com.ferry.notification.core.email.history.EmailHistoryGateway;
import com.ferry.notification.core.email.passwordchanged.DefaultPasswordChangedEmailUseCase;
import com.ferry.notification.core.email.passwordchanged.PasswordChangedEmailComposer;
import com.ferry.notification.core.email.passwordchanged.PasswordChangedEmailUseCase;
import com.ferry.notification.core.email.send.EmailSendGateway;
import com.ferry.notification.core.email.tenantregistration.DefaultTenantRegistrationEmailUseCase;
import com.ferry.notification.core.email.tenantregistration.TenantRegistrationEmailComposer;
import com.ferry.notification.core.email.tenantregistration.TenantRegistrationEmailUseCase;
import com.ferry.notification.core.staffnotification.assigned.DefaultStaffAssignedNotificationUseCase;
import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationGateway;
import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationUseCase;
import com.ferry.notification.core.staffnotification.exportfinished.DefaultOrderExportNotificationUseCase;
import com.ferry.notification.core.staffnotification.exportfinished.OrderExportNotificationGateway;
import com.ferry.notification.core.staffnotification.exportfinished.OrderExportNotificationUseCase;
import com.ferry.notification.core.staffnotification.list.DefaultStaffNotificationListUseCase;
import com.ferry.notification.core.staffnotification.promotionexportfinished.DefaultPromotionExportNotificationUseCase;
import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationGateway;
import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationUseCase;
import com.ferry.notification.core.staffnotification.list.StaffNotificationListGateway;
import com.ferry.notification.core.staffnotification.list.StaffNotificationListUseCase;
import com.ferry.notification.core.staffnotification.push.StaffNotificationPushGateway;
import com.ferry.notification.core.staffnotification.read.DefaultStaffNotificationReadUseCase;
import com.ferry.notification.core.staffnotification.read.StaffNotificationReadGateway;
import com.ferry.notification.core.staffnotification.read.StaffNotificationReadUseCase;
import com.ferry.notification.core.staffnotification.readall.DefaultStaffNotificationReadAllUseCase;
import com.ferry.notification.core.staffnotification.readall.StaffNotificationReadAllGateway;
import com.ferry.notification.core.staffnotification.readall.StaffNotificationReadAllUseCase;
import com.ferry.notification.core.staffnotification.unreadcount.DefaultStaffNotificationUnreadCountUseCase;
import com.ferry.notification.core.staffnotification.unreadcount.StaffNotificationUnreadCountGateway;
import com.ferry.notification.core.staffnotification.unreadcount.StaffNotificationUnreadCountUseCase;
import com.ferry.notification.gateway.email.JpaEmailHistoryGateway;
import com.ferry.notification.gateway.email.SmtpEmailSendGateway;
import com.ferry.notification.gateway.email.ThymeleafForgottenPasswordEmailComposer;
import com.ferry.notification.gateway.email.ThymeleafPasswordChangedEmailComposer;
import com.ferry.notification.gateway.email.ThymeleafTenantRegistrationEmailComposer;
import com.ferry.notification.gateway.email.entity.EmailNotificationJpa;
import com.ferry.notification.gateway.email.repository.EmailNotificationJpaRepository;
import com.ferry.notification.gateway.staffnotification.JpaOrderExportNotificationGateway;
import com.ferry.notification.gateway.staffnotification.JpaPromotionExportNotificationGateway;
import com.ferry.notification.gateway.staffnotification.JpaStaffAssignedNotificationGateway;
import com.ferry.notification.gateway.staffnotification.JpaStaffNotificationListGateway;
import com.ferry.notification.gateway.staffnotification.JpaStaffNotificationReadAllGateway;
import com.ferry.notification.gateway.staffnotification.JpaStaffNotificationReadGateway;
import com.ferry.notification.gateway.staffnotification.JpaStaffNotificationUnreadCountGateway;
import com.ferry.notification.gateway.staffnotification.RedisStaffNotificationPushGateway;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import com.ferry.notification.webservice.staffnotification.stream.DefaultStaffNotificationSseHub;
import com.ferry.notification.webservice.staffnotification.stream.StaffNotificationSseHeartbeatScheduler;
import com.ferry.notification.webservice.staffnotification.stream.StaffNotificationSseHub;
import com.ferry.utils.crypto.AesGcmCryptoTool;
import com.ferry.utils.crypto.CryptoKeyConfig;
import com.ferry.utils.crypto.CryptoTool;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.generator.UlidGenerator;
import com.ferry.utils.json.DefaultJsonManager;
import com.ferry.utils.json.JsonManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@Slf4j
@Configuration
@EnableConfigurationProperties(CryptoKeysProperties.class)
public class NotificationWebConfig{

	@Bean
	IdGenerator idGenerator(){
		return new UlidGenerator();
	}

	@Bean
	CryptoTool cryptoTool(CryptoKeysProperties cryptoKeysProperties){
		return new AesGcmCryptoTool(CryptoKeyConfig.of(cryptoKeysProperties.activeKeyId(),
				cryptoKeysProperties.keys(), cryptoKeysProperties.blindIndexKey(),
				cryptoKeysProperties.allowPlaintextRead()));
	}

	// app.crypto.allow-plaintext-read is true, then flip it to false
//	@Bean
	ApplicationRunner cryptoBackfillRunner(EmailNotificationJpaRepository emailNotificationJpaRepository,
	                                       CryptoTool cryptoTool){
		return _ -> {
			List<EmailNotificationJpa> notifications = emailNotificationJpaRepository.findAll();
			notifications.forEach(entity -> entity.backfill(cryptoTool));
			emailNotificationJpaRepository.saveAll(notifications);
			log.atInfo().log(() -> "Crypto backfill done: " + notifications.size() + " email notifications");
		};
	}

	@Bean
	JsonManager jsonManager(ObjectMapper objectMapper){
		return new DefaultJsonManager(objectMapper);
	}

	@Bean
	ITemplateEngine emailTemplateEngine(){
		ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
		templateResolver.setPrefix("templates/mail/");
		templateResolver.setSuffix(".html");
		templateResolver.setTemplateMode(TemplateMode.HTML);
		templateResolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
		templateResolver.setCacheable(true);
		TemplateEngine templateEngine = new TemplateEngine();
		templateEngine.setTemplateResolver(templateResolver);
		return templateEngine;
	}

	@Bean
	TenantRegistrationEmailComposer tenantRegistrationEmailComposer(ITemplateEngine emailTemplateEngine,
	                                                                @Value("${app.notification.confirmation.base-url}") String confirmationBaseUrl){
		return new ThymeleafTenantRegistrationEmailComposer(emailTemplateEngine, confirmationBaseUrl);
	}

	@Bean
	EmailSendGateway emailSendGateway(JavaMailSender javaMailSender,
	                                  @Value("${app.mail.sender}") String senderAddress){
		return new SmtpEmailSendGateway(javaMailSender, senderAddress);
	}

	@Bean
	EmailHistoryGateway emailHistoryGateway(EmailNotificationJpaRepository emailNotificationJpaRepository,
	                                        IdGenerator idGenerator,
	                                        CryptoTool cryptoTool){
		return new JpaEmailHistoryGateway(emailNotificationJpaRepository, idGenerator, cryptoTool);
	}

	@Bean
	TenantRegistrationEmailUseCase tenantRegistrationEmailUseCase(TenantRegistrationEmailComposer tenantRegistrationEmailComposer,
	                                                              EmailSendGateway emailSendGateway,
	                                                              EmailHistoryGateway emailHistoryGateway){
		return new DefaultTenantRegistrationEmailUseCase(tenantRegistrationEmailComposer, emailSendGateway, emailHistoryGateway);
	}

	@Bean
	ForgottenPasswordEmailComposer forgottenPasswordEmailComposer(ITemplateEngine emailTemplateEngine){
		return new ThymeleafForgottenPasswordEmailComposer(emailTemplateEngine);
	}

	@Bean
	ForgottenPasswordEmailUseCase forgottenPasswordEmailUseCase(ForgottenPasswordEmailComposer forgottenPasswordEmailComposer,
	                                                            EmailSendGateway emailSendGateway,
	                                                            EmailHistoryGateway emailHistoryGateway){
		return new DefaultForgottenPasswordEmailUseCase(forgottenPasswordEmailComposer, emailSendGateway, emailHistoryGateway);
	}

	@Bean
	PasswordChangedEmailComposer passwordChangedEmailComposer(ITemplateEngine emailTemplateEngine){
		return new ThymeleafPasswordChangedEmailComposer(emailTemplateEngine);
	}

	@Bean
	PasswordChangedEmailUseCase passwordChangedEmailUseCase(PasswordChangedEmailComposer passwordChangedEmailComposer,
	                                                        EmailSendGateway emailSendGateway,
	                                                        EmailHistoryGateway emailHistoryGateway){
		return new DefaultPasswordChangedEmailUseCase(passwordChangedEmailComposer, emailSendGateway, emailHistoryGateway);
	}

	@Bean
	StaffNotificationPushGateway staffNotificationPushGateway(StringRedisTemplate stringRedisTemplate,
	                                                          JsonManager jsonManager,
	                                                          @Value("${app.notification.push.channel}") String channel){
		return new RedisStaffNotificationPushGateway(stringRedisTemplate, jsonManager, channel);
	}

	@Bean
	StaffAssignedNotificationGateway staffAssignedNotificationGateway(StaffNotificationJpaRepository staffNotificationJpaRepository,
	                                                                  IdGenerator idGenerator){
		return new JpaStaffAssignedNotificationGateway(staffNotificationJpaRepository, idGenerator);
	}

	@Bean
	StaffAssignedNotificationUseCase staffAssignedNotificationUseCase(StaffAssignedNotificationGateway staffAssignedNotificationGateway,
	                                                                  StaffNotificationPushGateway staffNotificationPushGateway){
		return new DefaultStaffAssignedNotificationUseCase(staffAssignedNotificationGateway, staffNotificationPushGateway);
	}

	@Bean
	OrderExportNotificationGateway orderExportNotificationGateway(StaffNotificationJpaRepository staffNotificationJpaRepository,
	                                                              IdGenerator idGenerator){
		return new JpaOrderExportNotificationGateway(staffNotificationJpaRepository, idGenerator);
	}

	@Bean
	OrderExportNotificationUseCase orderExportNotificationUseCase(OrderExportNotificationGateway orderExportNotificationGateway,
	                                                              StaffNotificationPushGateway staffNotificationPushGateway){
		return new DefaultOrderExportNotificationUseCase(orderExportNotificationGateway, staffNotificationPushGateway);
	}

	@Bean
	PromotionExportNotificationGateway promotionExportNotificationGateway(StaffNotificationJpaRepository staffNotificationJpaRepository,
	                                                                      IdGenerator idGenerator){
		return new JpaPromotionExportNotificationGateway(staffNotificationJpaRepository, idGenerator);
	}

	@Bean
	PromotionExportNotificationUseCase promotionExportNotificationUseCase(PromotionExportNotificationGateway promotionExportNotificationGateway,
	                                                                      StaffNotificationPushGateway staffNotificationPushGateway){
		return new DefaultPromotionExportNotificationUseCase(promotionExportNotificationGateway,
				staffNotificationPushGateway);
	}

	@Bean
	StaffNotificationListGateway staffNotificationListGateway(StaffNotificationJpaRepository staffNotificationJpaRepository){
		return new JpaStaffNotificationListGateway(staffNotificationJpaRepository);
	}

	@Bean
	StaffNotificationListUseCase staffNotificationListUseCase(StaffNotificationListGateway staffNotificationListGateway){
		return new DefaultStaffNotificationListUseCase(staffNotificationListGateway);
	}

	@Bean
	StaffNotificationUnreadCountGateway staffNotificationUnreadCountGateway(StaffNotificationJpaRepository staffNotificationJpaRepository){
		return new JpaStaffNotificationUnreadCountGateway(staffNotificationJpaRepository);
	}

	@Bean
	StaffNotificationUnreadCountUseCase staffNotificationUnreadCountUseCase(StaffNotificationUnreadCountGateway staffNotificationUnreadCountGateway){
		return new DefaultStaffNotificationUnreadCountUseCase(staffNotificationUnreadCountGateway);
	}

	@Bean
	StaffNotificationReadGateway staffNotificationReadGateway(StaffNotificationJpaRepository staffNotificationJpaRepository){
		return new JpaStaffNotificationReadGateway(staffNotificationJpaRepository);
	}

	@Bean
	StaffNotificationReadUseCase staffNotificationReadUseCase(StaffNotificationReadGateway staffNotificationReadGateway){
		return new DefaultStaffNotificationReadUseCase(staffNotificationReadGateway);
	}

	@Bean
	StaffNotificationReadAllGateway staffNotificationReadAllGateway(StaffNotificationJpaRepository staffNotificationJpaRepository){
		return new JpaStaffNotificationReadAllGateway(staffNotificationJpaRepository);
	}

	@Bean
	StaffNotificationReadAllUseCase staffNotificationReadAllUseCase(StaffNotificationReadAllGateway staffNotificationReadAllGateway){
		return new DefaultStaffNotificationReadAllUseCase(staffNotificationReadAllGateway);
	}

	@Bean
	StaffNotificationSseHub staffNotificationSseHub(@Value("${app.notification.sse.timeout}") Duration timeout,
	                                                @Value("${app.notification.sse.max-connections-per-staff}") int maxConnectionsPerStaff){
		return new DefaultStaffNotificationSseHub(timeout, maxConnectionsPerStaff);
	}

	@Bean
	@Lazy(false)
	StaffNotificationSseHeartbeatScheduler staffNotificationSseHeartbeatScheduler(StaffNotificationSseHub staffNotificationSseHub){
		return new StaffNotificationSseHeartbeatScheduler(staffNotificationSseHub);
	}

}

package com.ferry.user.webservice.config;

import com.ferry.user.core.analytics.UserAnalyticsPublisher;
import com.ferry.user.core.analytics.backfill.*;
import com.ferry.user.core.analytics.sweep.DefaultUserAnalyticsOutboxSweepUseCase;
import com.ferry.user.core.analytics.sweep.UserAnalyticsOutboxSweepGateway;
import com.ferry.user.core.analytics.sweep.UserAnalyticsOutboxSweepUseCase;
import com.ferry.user.core.audit.AuthAuditLog;
import com.ferry.user.core.customer.delete.CustomerDeleteGateway;
import com.ferry.user.core.customer.delete.CustomerDeleteUseCase;
import com.ferry.user.core.customer.delete.DefaultCustomerDeleteUseCase;
import com.ferry.user.core.customer.detail.CustomerDetailGateway;
import com.ferry.user.core.customer.detail.CustomerDetailUseCase;
import com.ferry.user.core.customer.detail.DefaultCustomerDetailUseCase;
import com.ferry.user.core.customer.list.CustomerListGateway;
import com.ferry.user.core.customer.list.CustomerListUseCase;
import com.ferry.user.core.customer.list.DefaultCustomerListUseCase;
import com.ferry.user.core.customer.names.CustomerNamesGateway;
import com.ferry.user.core.customer.names.CustomerNamesUseCase;
import com.ferry.user.core.customer.names.DefaultCustomerNamesUseCase;
import com.ferry.user.core.customer.registration.CustomerRegistrationGateway;
import com.ferry.user.core.customer.registration.CustomerRegistrationUseCase;
import com.ferry.user.core.customer.registration.DefaultCustomerRegistrationUseCase;
import com.ferry.user.core.customer.update.CustomerUpdateGateway;
import com.ferry.user.core.customer.update.CustomerUpdateUseCase;
import com.ferry.user.core.customer.update.DefaultCustomerUpdateUseCase;
import com.ferry.user.core.customer.verification.CustomerVerificationGateway;
import com.ferry.user.core.customer.verification.CustomerVerificationUseCase;
import com.ferry.user.core.customer.verification.DefaultCustomerVerificationUseCase;
import com.ferry.user.core.staff.avatar.confirm.DefaultStaffAvatarConfirmUseCase;
import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmGateway;
import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmUseCase;
import com.ferry.user.core.staff.avatar.delete.DefaultStaffAvatarDeleteUseCase;
import com.ferry.user.core.staff.avatar.delete.StaffAvatarDeleteGateway;
import com.ferry.user.core.staff.avatar.delete.StaffAvatarDeleteUseCase;
import com.ferry.user.core.staff.avatar.uploadurl.DefaultStaffAvatarUploadUrlUseCase;
import com.ferry.user.core.staff.avatar.uploadurl.StaffAvatarUploadUrlUseCase;
import com.ferry.user.core.staff.delete.DefaultStaffDeleteUseCase;
import com.ferry.user.core.staff.delete.StaffDeleteGateway;
import com.ferry.user.core.staff.delete.StaffDeleteUseCase;
import com.ferry.user.core.staff.detail.DefaultStaffDetailUseCase;
import com.ferry.user.core.staff.detail.StaffDetailGateway;
import com.ferry.user.core.staff.detail.StaffDetailUseCase;
import com.ferry.user.core.staff.forgotpassword.DefaultStaffForgottenPasswordUseCase;
import com.ferry.user.core.staff.forgotpassword.StaffForgottenPasswordGateway;
import com.ferry.user.core.staff.forgotpassword.StaffForgottenPasswordUseCase;
import com.ferry.user.core.staff.list.DefaultStaffListUseCase;
import com.ferry.user.core.staff.list.StaffListGateway;
import com.ferry.user.core.staff.list.StaffListUseCase;
import com.ferry.user.core.staff.login.DefaultStaffLoginUseCase;
import com.ferry.user.core.staff.login.StaffLoginGateway;
import com.ferry.user.core.staff.login.StaffLoginUseCase;
import com.ferry.user.core.staff.logout.DefaultStaffLogoutUseCase;
import com.ferry.user.core.staff.logout.StaffLogoutGateway;
import com.ferry.user.core.staff.logout.StaffLogoutUseCase;
import com.ferry.user.core.staff.names.DefaultStaffNamesUseCase;
import com.ferry.user.core.staff.names.StaffNamesGateway;
import com.ferry.user.core.staff.names.StaffNamesUseCase;
import com.ferry.user.core.staff.refreshtoken.DefaultStaffRefreshTokenUseCase;
import com.ferry.user.core.staff.refreshtoken.StaffRefreshTokenGateway;
import com.ferry.user.core.staff.refreshtoken.StaffRefreshTokenUseCase;
import com.ferry.user.core.staff.registration.DefaultStaffRegistrationUseCase;
import com.ferry.user.core.staff.registration.StaffRegistrationGateway;
import com.ferry.user.core.staff.registration.StaffRegistrationUseCase;
import com.ferry.user.core.staff.resetpassword.DefaultStaffResetPasswordUseCase;
import com.ferry.user.core.staff.resetpassword.StaffResetPasswordGateway;
import com.ferry.user.core.staff.resetpassword.StaffResetPasswordUseCase;
import com.ferry.user.core.staff.submitotp.DefaultStaffSubmitOtpUseCase;
import com.ferry.user.core.staff.submitotp.StaffSubmitOtpUseCase;
import com.ferry.user.core.staff.update.DefaultStaffUpdateUseCase;
import com.ferry.user.core.staff.update.StaffUpdateGateway;
import com.ferry.user.core.staff.update.StaffUpdateUseCase;
import com.ferry.user.core.tenant.avatar.confirm.DefaultTenantAvatarConfirmUseCase;
import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmGateway;
import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmUseCase;
import com.ferry.user.core.tenant.avatar.delete.DefaultTenantAvatarDeleteUseCase;
import com.ferry.user.core.tenant.avatar.delete.TenantAvatarDeleteGateway;
import com.ferry.user.core.tenant.avatar.delete.TenantAvatarDeleteUseCase;
import com.ferry.user.core.tenant.avatar.uploadurl.DefaultTenantAvatarUploadUrlUseCase;
import com.ferry.user.core.tenant.avatar.uploadurl.TenantAvatarUploadUrlUseCase;
import com.ferry.user.core.tenant.confirmregistration.DefaultTenantConfirmRegistrationUseCase;
import com.ferry.user.core.tenant.confirmregistration.TenantConfirmRegistrationGateway;
import com.ferry.user.core.tenant.confirmregistration.TenantConfirmRegistrationUseCase;
import com.ferry.user.core.tenant.detail.DefaultTenantDetailUseCase;
import com.ferry.user.core.tenant.detail.TenantDetailGateway;
import com.ferry.user.core.tenant.detail.TenantDetailUseCase;
import com.ferry.user.core.tenant.expiration.DefaultTenantExpirationUseCase;
import com.ferry.user.core.tenant.expiration.TenantExpirationGateway;
import com.ferry.user.core.tenant.expiration.TenantExpirationUseCase;
import com.ferry.user.core.tenant.registration.DefaultTenantRegistrationUseCase;
import com.ferry.user.core.tenant.registration.TenantRegistrationGateway;
import com.ferry.user.core.tenant.registration.TenantRegistrationUseCase;
import com.ferry.user.core.tenant.registration.VerificationGateway;
import com.ferry.user.core.tenant.resendconfirmation.DefaultTenantResendConfirmationUseCase;
import com.ferry.user.core.tenant.resendconfirmation.TenantResendConfirmationGateway;
import com.ferry.user.core.tenant.resendconfirmation.TenantResendConfirmationUseCase;
import com.ferry.user.core.tenant.update.DefaultTenantUpdateUseCase;
import com.ferry.user.core.tenant.update.TenantUpdateGateway;
import com.ferry.user.core.tenant.update.TenantUpdateUseCase;
import com.ferry.user.core.tools.*;
import com.ferry.user.gateway.analytics.*;
import com.ferry.user.gateway.analytics.repository.UserAnalyticsEventJpaRepository;
import com.ferry.user.gateway.customer.*;
import com.ferry.user.gateway.customer.repository.CustomerAddressJpaRepository;
import com.ferry.user.gateway.customer.repository.CustomerEmailJpaRepository;
import com.ferry.user.gateway.customer.repository.CustomerJpaRepository;
import com.ferry.user.gateway.customer.repository.CustomerPhoneJpaRepository;
import com.ferry.user.gateway.notification.entity.EmailTriggerJpa;
import com.ferry.user.gateway.notification.repository.EmailTriggerJpaRepository;
import com.ferry.user.gateway.redis.RedisUserEmailPublisher;
import com.ferry.user.gateway.session.JpaStaffSessionGateway;
import com.ferry.user.gateway.session.repository.UserSessionJpaRepository;
import com.ferry.user.gateway.staff.*;
import com.ferry.user.gateway.staff.entity.StaffAddressJpa;
import com.ferry.user.gateway.staff.entity.StaffEmailJpa;
import com.ferry.user.gateway.staff.entity.StaffPhoneJpa;
import com.ferry.user.gateway.staff.repository.*;
import com.ferry.user.gateway.storage.B2AvatarStorage;
import com.ferry.user.gateway.tenant.*;
import com.ferry.user.gateway.tenant.repository.TenantAvatarJpaRepository;
import com.ferry.user.gateway.tenant.repository.TenantJpaRepository;
import com.ferry.user.webservice.analytics.sweep.UserAnalyticsOutboxScheduler;
import com.ferry.user.webservice.audit.Slf4jAuthAuditLog;
import com.ferry.user.webservice.tenant.expiration.TenantExpirationScheduler;
import com.ferry.user.webservice.tools.Argon2PasswordTool;
import com.ferry.user.webservice.tools.DefaultUserCacheManager;
import com.ferry.user.webservice.tools.RequestResponseTimeFloor;
import com.ferry.utils.cache.CacheHandler;
import com.ferry.utils.cache.DefaultCacheHandler;
import com.ferry.utils.crypto.AesGcmCryptoTool;
import com.ferry.utils.crypto.CryptoKeyConfig;
import com.ferry.utils.crypto.CryptoTool;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.generator.UlidGenerator;
import com.ferry.utils.json.DefaultJsonManager;
import com.ferry.utils.json.JsonManager;
import com.password4j.Argon2Function;
import com.password4j.types.Argon2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password4j.Argon2Password4jPasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Duration;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

@Slf4j
@Configuration
@Lazy
@EnableConfigurationProperties({CryptoKeysProperties.class, UserInternalKeysProperties.class,
		AvatarStorageProperties.class})
public class UserWebConfig{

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

//	@Bean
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

	@Bean
	CustomerRegistrationGateway customerRegistrationGateway(CustomerJpaRepository customerJpaRepository,
	                                                        CustomerEmailJpaRepository customerEmailJpaRepository,
	                                                        CustomerPhoneJpaRepository customerPhoneJpaRepository,
	                                                        CustomerAddressJpaRepository customerAddressJpaRepository,
	                                                        TenantJpaRepository tenantJpaRepository,
	                                                        IdGenerator idGenerator,
	                                                        CryptoTool cryptoTool){
		return new JpaCustomerRegistrationGateway(customerJpaRepository, customerEmailJpaRepository,
				customerPhoneJpaRepository, customerAddressJpaRepository, tenantJpaRepository, idGenerator,
				cryptoTool);
	}

	@Bean
	CustomerRegistrationUseCase customerRegistrationUseCase(CustomerRegistrationGateway customerRegistrationGateway,
	                                                        UserAnalyticsPublisher userAnalyticsPublisher){
		return new DefaultCustomerRegistrationUseCase(customerRegistrationGateway, userAnalyticsPublisher);
	}

	@Bean
	CustomerListGateway customerListGateway(CustomerJpaRepository customerJpaRepository,
	                                        CustomerEmailJpaRepository customerEmailJpaRepository,
	                                        CustomerPhoneJpaRepository customerPhoneJpaRepository,
	                                        CustomerAddressJpaRepository customerAddressJpaRepository,
	                                        CryptoTool cryptoTool){
		return new JpaCustomerListGateway(customerJpaRepository, customerEmailJpaRepository,
				customerPhoneJpaRepository, customerAddressJpaRepository, cryptoTool);
	}

	@Bean
	CustomerListUseCase customerListUseCase(CustomerListGateway customerListGateway){
		return new DefaultCustomerListUseCase(customerListGateway);
	}

	@Bean
	CustomerDetailGateway customerDetailGateway(CustomerJpaRepository customerJpaRepository,
	                                            CustomerEmailJpaRepository customerEmailJpaRepository,
	                                            CustomerPhoneJpaRepository customerPhoneJpaRepository,
	                                            CustomerAddressJpaRepository customerAddressJpaRepository,
	                                            CryptoTool cryptoTool){
		return new JpaCustomerDetailGateway(customerJpaRepository, customerEmailJpaRepository,
				customerPhoneJpaRepository, customerAddressJpaRepository, cryptoTool);
	}

	@Bean
	CustomerDetailUseCase customerDetailUseCase(CustomerDetailGateway customerDetailGateway){
		return new DefaultCustomerDetailUseCase(customerDetailGateway);
	}

	@Bean
	StaffNamesGateway staffNamesGateway(StaffJpaRepository staffJpaRepository){
		return new JpaStaffNamesGateway(staffJpaRepository);
	}

	@Bean
	StaffNamesUseCase staffNamesUseCase(StaffNamesGateway staffNamesGateway){
		return new DefaultStaffNamesUseCase(staffNamesGateway);
	}

	@Bean
	CustomerNamesGateway customerNamesGateway(CustomerJpaRepository customerJpaRepository){
		return new JpaCustomerNamesGateway(customerJpaRepository);
	}

	@Bean
	CustomerNamesUseCase customerNamesUseCase(CustomerNamesGateway customerNamesGateway){
		return new DefaultCustomerNamesUseCase(customerNamesGateway);
	}

	@Bean
	CustomerUpdateGateway customerUpdateGateway(CustomerJpaRepository customerJpaRepository,
	                                            CustomerEmailJpaRepository customerEmailJpaRepository,
	                                            CustomerPhoneJpaRepository customerPhoneJpaRepository,
	                                            CustomerAddressJpaRepository customerAddressJpaRepository,
	                                            TenantJpaRepository tenantJpaRepository,
	                                            IdGenerator idGenerator,
	                                            CryptoTool cryptoTool){
		return new JpaCustomerUpdateGateway(customerJpaRepository, customerEmailJpaRepository,
				customerPhoneJpaRepository, customerAddressJpaRepository, tenantJpaRepository, idGenerator,
				cryptoTool);
	}

	@Bean
	CustomerUpdateUseCase customerUpdateUseCase(CustomerUpdateGateway customerUpdateGateway){
		return new DefaultCustomerUpdateUseCase(customerUpdateGateway);
	}

	@Bean
	CustomerDeleteGateway customerDeleteGateway(CustomerJpaRepository customerJpaRepository,
	                                            CustomerEmailJpaRepository customerEmailJpaRepository,
	                                            CustomerPhoneJpaRepository customerPhoneJpaRepository,
	                                            CustomerAddressJpaRepository customerAddressJpaRepository,
	                                            TenantJpaRepository tenantJpaRepository){
		return new JpaCustomerDeleteGateway(customerJpaRepository, customerEmailJpaRepository,
				customerPhoneJpaRepository, customerAddressJpaRepository, tenantJpaRepository);
	}

	@Bean
	CustomerDeleteUseCase customerDeleteUseCase(CustomerDeleteGateway customerDeleteGateway,
	                                            UserAnalyticsPublisher userAnalyticsPublisher){
		return new DefaultCustomerDeleteUseCase(customerDeleteGateway, userAnalyticsPublisher);
	}

	@Bean
	CustomerVerificationGateway customerVerificationGateway(CustomerJpaRepository customerJpaRepository){
		return new JpaCustomerVerificationGateway(customerJpaRepository);
	}

	@Bean
	CustomerVerificationUseCase customerVerificationUseCase(CustomerVerificationGateway customerVerificationGateway){
		return new DefaultCustomerVerificationUseCase(customerVerificationGateway);
	}

	@Bean
	TenantRegistrationGateway tenantRegistrationGateway(IdGenerator idGenerator,
	                                                    TenantJpaRepository tenantJpaRepository,
	                                                    StaffJpaRepository staffJpaRepository,
	                                                    StaffRegistrationUseCase staffRegistrationUseCase){
		return new JpaTenantRegistrationGateway(idGenerator, tenantJpaRepository, staffJpaRepository,
				staffRegistrationUseCase);
	}

	@Bean
	UserEmailPublisher tenantRegistrationEmailGateway(EmailTriggerJpaRepository emailTriggerJpaRepository,
	                                                  IdGenerator idGenerator, JsonManager jsonManager,
	                                                  CryptoTool cryptoTool,
	                                                  StringRedisTemplate stringRedisTemplate,
	                                                  PlatformTransactionManager transactionManager,
	                                                  @Value("${app.notification.stream.email.key}") String streamEmailKey){
		return new RedisUserEmailPublisher(emailTriggerJpaRepository, idGenerator, jsonManager, cryptoTool,
				stringRedisTemplate, transactionManager, streamEmailKey);
	}

	@Bean
	TenantRegistrationUseCase tenantRegistrationUseCase(TenantRegistrationGateway tenantRegistrationGateway,
	                                                    UserEmailPublisher emailPublisher,
	                                                    VerificationGateway verificationGateway,
	                                                    UserCacheManager userCacheManager,
	                                                    AuthAuditLog authAuditLog,
	                                                    ResponseTimeFloor responseTimeFloor){
		return new DefaultTenantRegistrationUseCase(tenantRegistrationGateway, emailPublisher,
				verificationGateway, userCacheManager, authAuditLog, responseTimeFloor);
	}

	@Bean
	TenantConfirmRegistrationGateway tenantConfirmRegistrationGateway(TenantJpaRepository tenantJpaRepository){
		return new JpaTenantConfirmRegistrationGateway(tenantJpaRepository);
	}

	@Bean
	TenantConfirmRegistrationUseCase tenantConfirmRegistrationUseCase(TenantConfirmRegistrationGateway tenantConfirmRegistrationGateway,
	                                                                  UserCacheManager userCacheManager,
	                                                                  AuthAuditLog authAuditLog){
		return new DefaultTenantConfirmRegistrationUseCase(tenantConfirmRegistrationGateway, userCacheManager,
				authAuditLog);
	}

	@Bean
	TenantResendConfirmationGateway tenantResendConfirmationGateway(TenantJpaRepository tenantJpaRepository,
	                                                                StaffEmailJpaRepository staffEmailJpaRepository,
	                                                                CryptoTool cryptoTool){
		return new JpaTenantResendConfirmationGateway(tenantJpaRepository, staffEmailJpaRepository, cryptoTool);
	}

	@Bean
	TenantResendConfirmationUseCase tenantResendConfirmationUseCase(TenantResendConfirmationGateway tenantResendConfirmationGateway,
	                                                                UserEmailPublisher emailPublisher,
	                                                                UserCacheManager userCacheManager,
	                                                                AuthAuditLog authAuditLog,
	                                                                ResponseTimeFloor responseTimeFloor){
		return new DefaultTenantResendConfirmationUseCase(tenantResendConfirmationGateway, emailPublisher,
				userCacheManager, authAuditLog, responseTimeFloor);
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

	@Bean
	VerificationGateway turnstileVerificationGateway(JsonManager jsonManager,
	                                                 @Value("${app.turnstile.secret-key}") String secretKey,
	                                                 @Value("${app.turnstile.verify-url}") String verifyUrl){
		return new CloudflareVerificationGateway(jsonManager, secretKey, verifyUrl);
	}

	@Bean
	StaffRegistrationGateway staffRegistrationGateway(StaffJpaRepository staffJpaRepository,
	                                                  StaffPasswordJpaRepository staffPasswordJpaRepository,
	                                                  StaffEmailJpaRepository staffEmailJpaRepository,
	                                                  StaffAddressJpaRepository staffAddressJpaRepository,
	                                                  StaffPhoneJpaRepository staffPhoneJpaRepository,
													  TenantJpaRepository tenantJpaRepository,
	                                                  IdGenerator idGenerator,
	                                                  CryptoTool cryptoTool){
		return new JpaStaffRegistrationGateway(staffJpaRepository, staffPasswordJpaRepository, staffEmailJpaRepository,
				staffAddressJpaRepository, staffPhoneJpaRepository, tenantJpaRepository, idGenerator, cryptoTool);
	}

	@Bean
	StaffRegistrationUseCase staffRegistrationUseCase(StaffRegistrationGateway staffRegistrationGateway,
	                                                  PasswordTool passwordTool,
	                                                  UserAnalyticsPublisher userAnalyticsPublisher,
	                                                  PasswordSubjectGateway passwordSubjectGateway,
	                                                  AuthAuditLog authAuditLog){
		return new DefaultStaffRegistrationUseCase(staffRegistrationGateway, passwordTool, userAnalyticsPublisher,
				passwordSubjectGateway, authAuditLog);
	}

	@Bean
	AuthAuditLog authAuditLog(){
		return new Slf4jAuthAuditLog();
	}

	@Bean
	PasswordSubjectGateway passwordSubjectGateway(StaffJpaRepository staffJpaRepository,
	                                              StaffEmailJpaRepository staffEmailJpaRepository,
	                                              StaffPhoneJpaRepository staffPhoneJpaRepository,
	                                              TenantJpaRepository tenantJpaRepository,
	                                              CryptoTool cryptoTool){
		return new JpaPasswordSubjectGateway(staffJpaRepository, staffEmailJpaRepository, staffPhoneJpaRepository,
				tenantJpaRepository, cryptoTool);
	}

	@Bean
	StaffSessionGateway staffSessionGateway(UserSessionJpaRepository userSessionJpaRepository){
		return new JpaStaffSessionGateway(userSessionJpaRepository);
	}

	@Bean
	StaffSessionRevoker staffSessionRevoker(StaffSessionGateway staffSessionGateway, UserCacheManager userCacheManager){
		return new DefaultStaffSessionRevoker(staffSessionGateway, userCacheManager);
	}

	@Bean
	PasswordTool passwordTool(){
		Argon2Password4jPasswordEncoder passwordEncoder = new Argon2Password4jPasswordEncoder(
				Argon2Function.getInstance(15360, 2, 1, 32, Argon2.ID)
		);
		return new Argon2PasswordTool(passwordEncoder);
	}

	@Bean
	ResponseTimeFloor responseTimeFloor(){
		return new RequestResponseTimeFloor();
	}

	@Bean
	IdGenerator idGenerator(){
		return new UlidGenerator();
	}

	@Bean
	StaffLoginUseCase staffLoginUseCase(StaffLoginGateway staffLoginGateway, PasswordTool passwordTool,
	                                    TokenProcessor tokenProcessor, UserCacheManager userCacheManager,
	                                    VerificationGateway verificationGateway, AuthAuditLog authAuditLog){
		return new DefaultStaffLoginUseCase(staffLoginGateway, passwordTool, tokenProcessor, userCacheManager,
				verificationGateway, authAuditLog);
	}

	@Bean
	StaffLoginGateway staffLoginGateway(StaffJpaRepository staffJpaRepository,
	                                    UserSessionJpaRepository userSessionJpaRepository,
	                                    TenantJpaRepository tenantJpaRepository){
		return new JpaStaffLoginGateway(staffJpaRepository, userSessionJpaRepository, tenantJpaRepository);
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
	UserCacheManager userCacheManager(CacheHandler cacheHandler, JsonManager jsonManager){
		return new DefaultUserCacheManager(cacheHandler, jsonManager);
	}

	@Bean
	StaffDetailGateway staffDetailGateway(StaffJpaRepository staffJpaRepository,
	                                      StaffEmailJpaRepository staffEmailJpaRepository,
	                                      StaffPhoneJpaRepository staffPhoneJpaRepository,
	                                      StaffAddressJpaRepository staffAddressJpaRepository,
	                                      StaffAvatarJpaRepository staffAvatarJpaRepository,
	                                      TenantAvatarJpaRepository tenantAvatarJpaRepository,
	                                      CryptoTool cryptoTool){
		return new JpaStaffDetailGateway(staffJpaRepository,  staffEmailJpaRepository, staffPhoneJpaRepository,
				staffAddressJpaRepository, staffAvatarJpaRepository, tenantAvatarJpaRepository, cryptoTool);
	}

	@Bean
	StaffDetailUseCase staffDetailUseCase(StaffDetailGateway staffDetailGateway, AvatarStorage avatarStorage){
		return new DefaultStaffDetailUseCase(staffDetailGateway, avatarStorage);
	}

	@Bean
	StaffListGateway staffListGateway(StaffJpaRepository staffJpaRepository,
	                                  StaffEmailJpaRepository staffEmailJpaRepository,
	                                  StaffPhoneJpaRepository staffPhoneJpaRepository,
	                                  StaffAddressJpaRepository staffAddressJpaRepository,
	                                  CryptoTool cryptoTool){
		return new JpaStaffListGateway(staffJpaRepository, staffEmailJpaRepository, staffPhoneJpaRepository,
				staffAddressJpaRepository, cryptoTool);
	}

	@Bean
	StaffListUseCase staffListUseCase(StaffListGateway staffListGateway){
		return new DefaultStaffListUseCase(staffListGateway);
	}

	@Bean
	StaffRefreshTokenGateway staffRefreshTokenGateway(StaffJpaRepository staffJpaRepository,
	                                                  UserSessionJpaRepository userSessionJpaRepository,
	                                                  TenantJpaRepository tenantJpaRepository){
		return new JpaStaffRefreshTokenGateway(staffJpaRepository, userSessionJpaRepository, tenantJpaRepository);
	}

	@Bean
	StaffRefreshTokenUseCase staffRefreshTokenUseCase(StaffRefreshTokenGateway staffRefreshTokenGateway,
	                                                  TokenProcessor tokenProcessor, UserCacheManager userCacheManager,
	                                                  AuthAuditLog authAuditLog){
		return new DefaultStaffRefreshTokenUseCase(staffRefreshTokenGateway, tokenProcessor, userCacheManager,
				authAuditLog);
	}

	@Bean
	StaffLogoutGateway staffLogoutGateway(UserSessionJpaRepository userSessionJpaRepository){
		return new JpaStaffLogoutGateway(userSessionJpaRepository);
	}

	@Bean
	StaffLogoutUseCase staffLogoutUseCase(StaffLogoutGateway staffLogoutGateway, TokenProcessor tokenProcessor,
	                                      UserCacheManager userCacheManager, AuthAuditLog authAuditLog){
		return new DefaultStaffLogoutUseCase(staffLogoutGateway, tokenProcessor, userCacheManager, authAuditLog);
	}

	@Bean
	StaffForgottenPasswordGateway staffForgottenPasswordGateway(StaffEmailJpaRepository staffEmailJpaRepository,
	                                                            CryptoTool cryptoTool){
		return new JpaStaffForgottenPasswordGateway(staffEmailJpaRepository, cryptoTool);
	}

	@Bean
	StaffForgottenPasswordUseCase staffForgottenPasswordUseCase(StaffForgottenPasswordGateway staffForgottenPasswordGateway,
	                                                            UserEmailPublisher emailPublisher,
	                                                            UserCacheManager userCacheManager,
	                                                            AuthAuditLog authAuditLog,
	                                                            ResponseTimeFloor responseTimeFloor){
		return new DefaultStaffForgottenPasswordUseCase(staffForgottenPasswordGateway, emailPublisher,
				userCacheManager, authAuditLog, responseTimeFloor);
	}

	@Bean
	StaffSubmitOtpUseCase staffSubmitOtpUseCase(UserCacheManager userCacheManager, AuthAuditLog authAuditLog){
		return new DefaultStaffSubmitOtpUseCase(userCacheManager, authAuditLog);
	}

	@Bean
	StaffResetPasswordGateway staffResetPasswordGateway(StaffJpaRepository staffJpaRepository,
	                                                    StaffPasswordJpaRepository staffPasswordJpaRepository,
	                                                    StaffEmailJpaRepository staffEmailJpaRepository,
	                                                    IdGenerator idGenerator, CryptoTool cryptoTool){
		return new JpaStaffResetPasswordGateway(staffJpaRepository, staffPasswordJpaRepository,
				staffEmailJpaRepository, idGenerator, cryptoTool);
	}

	@Bean
	PasswordChangedNotifier passwordChangedNotifier(UserEmailPublisher emailPublisher){
		return new DefaultPasswordChangedNotifier(emailPublisher);
	}

	@Bean
	StaffResetPasswordUseCase staffResetPasswordUseCase(StaffResetPasswordGateway staffResetPasswordGateway,
	                                                    PasswordTool passwordTool, UserCacheManager userCacheManager,
	                                                    PasswordSubjectGateway passwordSubjectGateway,
	                                                    StaffSessionRevoker staffSessionRevoker,
	                                                    PasswordChangedNotifier passwordChangedNotifier,
	                                                    AuthAuditLog authAuditLog){
		return new DefaultStaffResetPasswordUseCase(staffResetPasswordGateway, passwordTool, userCacheManager,
				passwordSubjectGateway, staffSessionRevoker, passwordChangedNotifier, authAuditLog);
	}

	@Bean
	StaffDeleteGateway staffDeleteGateway(StaffJpaRepository staffJpaRepository,
	                                      TenantJpaRepository tenantJpaRepository){
		return new JpaStaffDeleteGateway(staffJpaRepository, tenantJpaRepository);
	}

	@Bean
	StaffDeleteUseCase staffDeleteUseCase(StaffDeleteGateway staffDeleteGateway,
	                                      UserAnalyticsPublisher userAnalyticsPublisher){
		return new DefaultStaffDeleteUseCase(staffDeleteGateway, userAnalyticsPublisher);
	}

	@Bean
	StaffUpdateGateway staffUpdateGateway(StaffJpaRepository staffJpaRepository,
	                                      StaffPasswordJpaRepository staffPasswordJpaRepository,
	                                      StaffEmailJpaRepository staffEmailJpaRepository,
	                                      StaffPhoneJpaRepository staffPhoneJpaRepository,
	                                      StaffAddressJpaRepository staffAddressJpaRepository,
	                                      TenantJpaRepository tenantJpaRepository,
	                                      IdGenerator idGenerator,
	                                      CryptoTool cryptoTool){
		return new JpaStaffUpdateGateway(staffJpaRepository, staffPasswordJpaRepository,
				staffEmailJpaRepository, staffPhoneJpaRepository, staffAddressJpaRepository, tenantJpaRepository,
				idGenerator, cryptoTool);
	}

	@Bean
	StaffUpdateUseCase staffUpdateUseCase(StaffUpdateGateway staffUpdateGateway, PasswordTool passwordTool,
	                                      PasswordSubjectGateway passwordSubjectGateway,
	                                      StaffSessionRevoker staffSessionRevoker,
	                                      PasswordChangedNotifier passwordChangedNotifier, AuthAuditLog authAuditLog){
		return new DefaultStaffUpdateUseCase(staffUpdateGateway, passwordTool, passwordSubjectGateway,
				staffSessionRevoker, passwordChangedNotifier, authAuditLog);
	}

	@Bean
	TenantDetailGateway tenantDetailGateway(TenantJpaRepository tenantJpaRepository){
		return new JpaTenantDetailGateway(tenantJpaRepository);
	}

	@Bean
	TenantDetailUseCase tenantDetailUseCase(TenantDetailGateway tenantDetailGateway){
		return new DefaultTenantDetailUseCase(tenantDetailGateway);
	}

	@Bean
	TenantUpdateGateway tenantUpdateGateway(TenantJpaRepository tenantJpaRepository){
		return new JpaTenantUpdateGateway(tenantJpaRepository);
	}

	@Bean
	TenantUpdateUseCase tenantUpdateUseCase(TenantUpdateGateway tenantUpdateGateway){
		return new DefaultTenantUpdateUseCase(tenantUpdateGateway);
	}

	@Bean
	S3Client avatarS3Client(AvatarStorageProperties properties){
		return S3Client.builder()
				.endpointOverride(URI.create(properties.endpoint()))
				.region(Region.of(properties.region()))
				.credentialsProvider(avatarCredentials(properties))
				.requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
				.responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
				.build();
	}

	@Bean
	S3Presigner avatarS3Presigner(AvatarStorageProperties properties){
		return S3Presigner.builder()
				.endpointOverride(URI.create(properties.endpoint()))
				.region(Region.of(properties.region()))
				.credentialsProvider(avatarCredentials(properties))
				.build();
	}

	private static AwsCredentialsProvider avatarCredentials(AvatarStorageProperties properties){
		return () -> AwsBasicCredentials.create(properties.keyId(), properties.applicationKey());
	}

	@Bean
	AvatarStorage avatarStorage(S3Client avatarS3Client, S3Presigner avatarS3Presigner, CacheHandler cacheHandler,
	                            IdGenerator idGenerator, AvatarStorageProperties properties){
		return new B2AvatarStorage(avatarS3Client, avatarS3Presigner, cacheHandler, idGenerator, properties.bucket(),
				properties.uploadTtl(), properties.downloadTtl());
	}

	@Bean
	StaffAvatarUploadUrlUseCase staffAvatarUploadUrlUseCase(AvatarStorage avatarStorage){
		return new DefaultStaffAvatarUploadUrlUseCase(avatarStorage);
	}

	@Bean
	StaffAvatarConfirmGateway staffAvatarConfirmGateway(StaffAvatarJpaRepository staffAvatarJpaRepository,
	                                                    StaffJpaRepository staffJpaRepository,
	                                                    IdGenerator idGenerator){
		return new JpaStaffAvatarConfirmGateway(staffAvatarJpaRepository, staffJpaRepository, idGenerator);
	}

	@Bean
	StaffAvatarConfirmUseCase staffAvatarConfirmUseCase(StaffAvatarConfirmGateway staffAvatarConfirmGateway,
	                                                    AvatarStorage avatarStorage){
		return new DefaultStaffAvatarConfirmUseCase(staffAvatarConfirmGateway, avatarStorage);
	}

	@Bean
	StaffAvatarDeleteGateway staffAvatarDeleteGateway(StaffAvatarJpaRepository staffAvatarJpaRepository){
		return new JpaStaffAvatarDeleteGateway(staffAvatarJpaRepository);
	}

	@Bean
	StaffAvatarDeleteUseCase staffAvatarDeleteUseCase(StaffAvatarDeleteGateway staffAvatarDeleteGateway,
	                                                  AvatarStorage avatarStorage){
		return new DefaultStaffAvatarDeleteUseCase(staffAvatarDeleteGateway, avatarStorage);
	}

	@Bean
	TenantAvatarUploadUrlUseCase tenantAvatarUploadUrlUseCase(AvatarStorage avatarStorage){
		return new DefaultTenantAvatarUploadUrlUseCase(avatarStorage);
	}

	@Bean
	TenantAvatarConfirmGateway tenantAvatarConfirmGateway(TenantAvatarJpaRepository tenantAvatarJpaRepository,
	                                                      TenantJpaRepository tenantJpaRepository,
	                                                      IdGenerator idGenerator){
		return new JpaTenantAvatarConfirmGateway(tenantAvatarJpaRepository, tenantJpaRepository, idGenerator);
	}

	@Bean
	TenantAvatarConfirmUseCase tenantAvatarConfirmUseCase(TenantAvatarConfirmGateway tenantAvatarConfirmGateway,
	                                                      AvatarStorage avatarStorage){
		return new DefaultTenantAvatarConfirmUseCase(tenantAvatarConfirmGateway, avatarStorage);
	}

	@Bean
	TenantAvatarDeleteGateway tenantAvatarDeleteGateway(TenantAvatarJpaRepository tenantAvatarJpaRepository){
		return new JpaTenantAvatarDeleteGateway(tenantAvatarJpaRepository);
	}

	@Bean
	TenantAvatarDeleteUseCase tenantAvatarDeleteUseCase(TenantAvatarDeleteGateway tenantAvatarDeleteGateway,
	                                                    AvatarStorage avatarStorage){
		return new DefaultTenantAvatarDeleteUseCase(tenantAvatarDeleteGateway, avatarStorage);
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
	@Lazy(false)
	UserAnalyticsOutboxScheduler analyticsOutboxScheduler(UserAnalyticsOutboxSweepUseCase analyticsOutboxSweepUseCase){
		UserAnalyticsOutboxScheduler scheduler = new UserAnalyticsOutboxScheduler(analyticsOutboxSweepUseCase);
		Thread.startVirtualThread(scheduler::sweep);
		return scheduler;
	}

	@Bean
	UserAnalyticsBackfillGateway analyticsBackfillGateway(StaffJpaRepository staffJpaRepository,
	                                                      CustomerJpaRepository customerJpaRepository){
		return new JpaUserAnalyticsBackfillGateway(staffJpaRepository, customerJpaRepository);
	}

	@Bean
	UserAnalyticsBackfillUseCase analyticsBackfillUseCase(UserAnalyticsBackfillGateway analyticsBackfillGateway,
	                                                      UserAnalyticsPublisher userAnalyticsPublisher,
	                                                      @Value("${app.analytics.outbox.backfill-batch-size}") int backfillBatchSize){
		return new DefaultUserAnalyticsBackfillUseCase(analyticsBackfillGateway, userAnalyticsPublisher,
				backfillBatchSize);
	}

//	@Bean
//	@Lazy(false)
//	@Profile("analytics-backfill")
	ApplicationRunner analyticsBackfillRunner(UserAnalyticsBackfillUseCase analyticsBackfillUseCase,
	                                          @Value("${app.analytics.backfill.tenant-id:}") String tenantId){
		return _ -> {
			UserAnalyticsBackfillResponse response = analyticsBackfillUseCase.execute(new UserAnalyticsBackfillRequest(tenantId));
			log.atInfo().log(() -> "Analytics backfill done: " + response.staffs() + " staff, " + response.customers() +
					" customer(s) published");
		};
	}

}

package com.ferry.analytics.webservice.config;

import com.clickhouse.client.api.Client;
import com.ferry.analytics.core.customer.summary.CustomerSummaryGateway;
import com.ferry.analytics.core.customer.summary.CustomerSummaryUseCase;
import com.ferry.analytics.core.customer.summary.DefaultCustomerSummaryUseCase;
import com.ferry.analytics.core.customer.top.DefaultTopCustomerUseCase;
import com.ferry.analytics.core.customer.top.TopCustomerGateway;
import com.ferry.analytics.core.customer.top.TopCustomerUseCase;
import com.ferry.analytics.core.customer.totals.CustomerTotalsGateway;
import com.ferry.analytics.core.customer.totals.CustomerTotalsUseCase;
import com.ferry.analytics.core.customer.totals.DefaultCustomerTotalsUseCase;
import com.ferry.analytics.core.dashboard.DashboardSummaryGateway;
import com.ferry.analytics.core.dashboard.DashboardSummaryUseCase;
import com.ferry.analytics.core.dashboard.DefaultDashboardSummaryUseCase;
import com.ferry.analytics.core.event.customer.CustomerEventGateway;
import com.ferry.analytics.core.event.customer.CustomerEventUseCase;
import com.ferry.analytics.core.event.customer.DefaultCustomerEventUseCase;
import com.ferry.analytics.core.event.laundryservice.DefaultLaundryServiceEventUseCase;
import com.ferry.analytics.core.event.laundryservice.LaundryServiceEventGateway;
import com.ferry.analytics.core.event.laundryservice.LaundryServiceEventUseCase;
import com.ferry.analytics.core.event.order.DefaultOrderEventUseCase;
import com.ferry.analytics.core.event.order.OrderEventGateway;
import com.ferry.analytics.core.event.order.OrderEventUseCase;
import com.ferry.analytics.core.event.promotion.DefaultPromotionEventUseCase;
import com.ferry.analytics.core.event.promotion.PromotionEventGateway;
import com.ferry.analytics.core.event.promotion.PromotionEventUseCase;
import com.ferry.analytics.core.event.staff.DefaultStaffEventUseCase;
import com.ferry.analytics.core.event.staff.StaffEventGateway;
import com.ferry.analytics.core.event.staff.StaffEventUseCase;
import com.ferry.analytics.core.export.order.create.DefaultOrderExportCreateUseCase;
import com.ferry.analytics.core.export.order.create.OrderExportCreateGateway;
import com.ferry.analytics.core.export.order.create.OrderExportCreateUseCase;
import com.ferry.analytics.core.export.order.download.DefaultOrderExportDownloadUseCase;
import com.ferry.analytics.core.export.order.download.OrderExportDownloadGateway;
import com.ferry.analytics.core.export.order.download.OrderExportDownloadUseCase;
import com.ferry.analytics.core.export.order.generate.DefaultOrderExportGenerateUseCase;
import com.ferry.analytics.core.export.order.generate.OrderExportGenerateGateway;
import com.ferry.analytics.core.export.order.generate.OrderExportGenerateUseCase;
import com.ferry.analytics.core.export.order.generate.OrderExportRowGateway;
import com.ferry.analytics.core.export.promotion.create.DefaultPromotionExportCreateUseCase;
import com.ferry.analytics.core.export.promotion.create.PromotionExportCreateGateway;
import com.ferry.analytics.core.export.promotion.create.PromotionExportCreateUseCase;
import com.ferry.analytics.core.export.promotion.download.DefaultPromotionExportDownloadUseCase;
import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadGateway;
import com.ferry.analytics.core.export.promotion.download.PromotionExportDownloadUseCase;
import com.ferry.analytics.core.export.promotion.generate.DefaultPromotionExportGenerateUseCase;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateGateway;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateUseCase;
import com.ferry.analytics.core.export.promotion.generate.PromotionExportRowGateway;
import com.ferry.analytics.core.promotion.DefaultPromotionSummaryUseCase;
import com.ferry.analytics.core.promotion.PromotionSummaryGateway;
import com.ferry.analytics.core.promotion.PromotionSummaryUseCase;
import com.ferry.analytics.core.report.DefaultReportUseCase;
import com.ferry.analytics.core.report.ReportGateway;
import com.ferry.analytics.core.report.ReportUseCase;
import com.ferry.analytics.core.service.DefaultServiceSummaryUseCase;
import com.ferry.analytics.core.service.ServiceSummaryGateway;
import com.ferry.analytics.core.service.ServiceSummaryUseCase;
import com.ferry.analytics.core.staff.DefaultStaffSummaryUseCase;
import com.ferry.analytics.core.staff.StaffSummaryGateway;
import com.ferry.analytics.core.staff.StaffSummaryUseCase;
import com.ferry.analytics.core.tools.OrderExportNotifier;
import com.ferry.analytics.core.tools.OrderExportStorage;
import com.ferry.analytics.core.tools.OrderExportFileWriter;
import com.ferry.analytics.core.tools.PromotionExportFileWriter;
import com.ferry.analytics.core.tools.PromotionExportNotifier;
import com.ferry.analytics.core.tools.PromotionExportStorage;
import com.ferry.analytics.gateway.common.ClickHouseAnalyticStore;
import com.ferry.analytics.gateway.common.AnalyticStore;
import com.ferry.analytics.gateway.customer.ClickHouseCustomerSummaryGateway;
import com.ferry.analytics.gateway.customer.ClickHouseCustomerTotalsGateway;
import com.ferry.analytics.gateway.customer.ClickHouseTopCustomerGateway;
import com.ferry.analytics.gateway.dashboard.ClickHouseDashboardSummaryGateway;
import com.ferry.analytics.gateway.event.ClickHouseCustomerEventGateway;
import com.ferry.analytics.gateway.event.ClickHouseLaundryServiceEventGateway;
import com.ferry.analytics.gateway.event.ClickHouseOrderEventGateway;
import com.ferry.analytics.gateway.event.ClickHousePromotionEventGateway;
import com.ferry.analytics.gateway.event.ClickHouseStaffEventGateway;
import com.ferry.analytics.gateway.export.B2OrderExportStorage;
import com.ferry.analytics.gateway.export.ClickHouseOrderExportRowGateway;
import com.ferry.analytics.gateway.export.CsvOrderExportFileWriter;
import com.ferry.analytics.gateway.export.FastExcelOrderExportFileWriter;
import com.ferry.analytics.gateway.export.FormatOrderExportFileWriter;
import com.ferry.analytics.gateway.export.OrderExportJobStore;
import com.ferry.analytics.gateway.export.RedisOrderExportCreateGateway;
import com.ferry.analytics.gateway.export.RedisOrderExportDownloadGateway;
import com.ferry.analytics.gateway.export.RedisOrderExportGenerateGateway;
import com.ferry.analytics.gateway.export.RedisOrderExportNotifier;
import com.ferry.analytics.gateway.export.B2PromotionExportStorage;
import com.ferry.analytics.gateway.export.ClickHousePromotionExportRowGateway;
import com.ferry.analytics.gateway.export.CsvPromotionExportFileWriter;
import com.ferry.analytics.gateway.export.FastExcelPromotionExportFileWriter;
import com.ferry.analytics.gateway.export.FormatPromotionExportFileWriter;
import com.ferry.analytics.gateway.export.PromotionExportJobStore;
import com.ferry.analytics.gateway.export.RedisPromotionExportCreateGateway;
import com.ferry.analytics.gateway.export.RedisPromotionExportDownloadGateway;
import com.ferry.analytics.gateway.export.RedisPromotionExportGenerateGateway;
import com.ferry.analytics.gateway.export.RedisPromotionExportNotifier;
import com.ferry.analytics.gateway.promotion.ClickHousePromotionSummaryGateway;
import com.ferry.analytics.gateway.report.ClickHouseReportGateway;
import com.ferry.analytics.gateway.service.ClickHouseServiceSummaryGateway;
import com.ferry.analytics.gateway.staff.ClickHouseStaffSummaryGateway;
import com.ferry.utils.json.DefaultJsonManager;
import com.ferry.utils.generator.IdGenerator;
import com.ferry.utils.generator.UlidGenerator;
import com.ferry.utils.json.JsonManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on September 2026    *
 ************************/

@Configuration
@Lazy
@EnableConfigurationProperties(OrderExportStorageProperties.class)
public class AnalyticsWebConfig{

	@Bean
	JsonManager jsonManager(ObjectMapper objectMapper){
		return new DefaultJsonManager(objectMapper);
	}

	@Bean
	Clock clock(){
		return Clock.systemUTC();
	}

	@Bean(destroyMethod = "close")
	Client clickHouseClient(@Value("${app.clickhouse.url}") String url,
	                        @Value("${app.clickhouse.database}") String database,
	                        @Value("${app.clickhouse.username}") String username,
	                        @Value("${app.clickhouse.password}") String password){
		return new Client.Builder()
				.addEndpoint(url)
				.setUsername(username)
				.setPassword(password)
				.setDefaultDatabase(database)
				.build();
	}

	@Bean
	AnalyticStore analyticStore(Client clickHouseClient, JsonManager jsonManager,
	                            @Value("${app.clickhouse.timeout:10s}") Duration timeout,
	                            @Value("${app.clickhouse.stream-timeout:2m}") Duration streamTimeout){
		return new ClickHouseAnalyticStore(clickHouseClient, jsonManager, timeout, streamTimeout);
	}

	@Bean
	OrderEventGateway orderEventGateway(AnalyticStore analyticStore){
		return new ClickHouseOrderEventGateway(analyticStore);
	}

	@Bean
	OrderEventUseCase orderEventUseCase(OrderEventGateway orderEventGateway){
		return new DefaultOrderEventUseCase(orderEventGateway);
	}

	@Bean
	LaundryServiceEventGateway laundryServiceEventGateway(AnalyticStore analyticStore){
		return new ClickHouseLaundryServiceEventGateway(analyticStore);
	}

	@Bean
	LaundryServiceEventUseCase laundryServiceEventUseCase(LaundryServiceEventGateway laundryServiceEventGateway){
		return new DefaultLaundryServiceEventUseCase(laundryServiceEventGateway);
	}

	@Bean
	DashboardSummaryGateway dashboardSummaryGateway(AnalyticStore analyticStore){
		return new ClickHouseDashboardSummaryGateway(analyticStore);
	}

	@Bean
	DashboardSummaryUseCase dashboardSummaryUseCase(DashboardSummaryGateway dashboardSummaryGateway, Clock clock){
		return new DefaultDashboardSummaryUseCase(dashboardSummaryGateway, clock);
	}

	@Bean
	ReportGateway reportGateway(AnalyticStore analyticStore){
		return new ClickHouseReportGateway(analyticStore);
	}

	@Bean
	ReportUseCase reportUseCase(ReportGateway reportGateway, Clock clock){
		return new DefaultReportUseCase(reportGateway, clock);
	}

	@Bean
	StaffEventGateway staffEventGateway(AnalyticStore analyticStore){
		return new ClickHouseStaffEventGateway(analyticStore);
	}

	@Bean
	StaffEventUseCase staffEventUseCase(StaffEventGateway staffEventGateway){
		return new DefaultStaffEventUseCase(staffEventGateway);
	}

	@Bean
	CustomerEventGateway customerEventGateway(AnalyticStore analyticStore){
		return new ClickHouseCustomerEventGateway(analyticStore);
	}

	@Bean
	CustomerEventUseCase customerEventUseCase(CustomerEventGateway customerEventGateway){
		return new DefaultCustomerEventUseCase(customerEventGateway);
	}

	@Bean
	PromotionEventGateway promotionEventGateway(AnalyticStore analyticStore){
		return new ClickHousePromotionEventGateway(analyticStore);
	}

	@Bean
	PromotionEventUseCase promotionEventUseCase(PromotionEventGateway promotionEventGateway){
		return new DefaultPromotionEventUseCase(promotionEventGateway);
	}

	@Bean
	StaffSummaryGateway staffSummaryGateway(AnalyticStore analyticStore){
		return new ClickHouseStaffSummaryGateway(analyticStore);
	}

	@Bean
	StaffSummaryUseCase staffSummaryUseCase(StaffSummaryGateway staffSummaryGateway, Clock clock){
		return new DefaultStaffSummaryUseCase(staffSummaryGateway, clock);
	}

	@Bean
	CustomerSummaryGateway customerSummaryGateway(AnalyticStore analyticStore){
		return new ClickHouseCustomerSummaryGateway(analyticStore);
	}

	@Bean
	CustomerSummaryUseCase customerSummaryUseCase(CustomerSummaryGateway customerSummaryGateway, Clock clock){
		return new DefaultCustomerSummaryUseCase(customerSummaryGateway, clock);
	}

	@Bean
	TopCustomerGateway topCustomerGateway(AnalyticStore analyticStore){
		return new ClickHouseTopCustomerGateway(analyticStore);
	}

	@Bean
	TopCustomerUseCase topCustomerUseCase(TopCustomerGateway topCustomerGateway, Clock clock){
		return new DefaultTopCustomerUseCase(topCustomerGateway, clock);
	}

	@Bean
	CustomerTotalsGateway customerTotalsGateway(AnalyticStore analyticStore){
		return new ClickHouseCustomerTotalsGateway(analyticStore);
	}

	@Bean
	CustomerTotalsUseCase customerTotalsUseCase(CustomerTotalsGateway customerTotalsGateway){
		return new DefaultCustomerTotalsUseCase(customerTotalsGateway);
	}

	@Bean
	PromotionSummaryGateway promotionSummaryGateway(AnalyticStore analyticStore){
		return new ClickHousePromotionSummaryGateway(analyticStore);
	}

	@Bean
	PromotionSummaryUseCase promotionSummaryUseCase(PromotionSummaryGateway promotionSummaryGateway, Clock clock){
		return new DefaultPromotionSummaryUseCase(promotionSummaryGateway, clock);
	}

	@Bean
	ServiceSummaryGateway serviceSummaryGateway(AnalyticStore analyticStore){
		return new ClickHouseServiceSummaryGateway(analyticStore);
	}

	@Bean
	ServiceSummaryUseCase serviceSummaryUseCase(ServiceSummaryGateway serviceSummaryGateway){
		return new DefaultServiceSummaryUseCase(serviceSummaryGateway);
	}

	@Bean
	IdGenerator idGenerator(){
		return new UlidGenerator();
	}

	@Bean
	S3Client orderExportS3Client(OrderExportStorageProperties properties){
		return S3Client.builder()
				.endpointOverride(URI.create(properties.endpoint()))
				.region(Region.of(properties.region()))
				.credentialsProvider(orderExportCredentials(properties))
				.requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
				.responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
				.build();
	}

	@Bean
	S3Presigner orderExportS3Presigner(OrderExportStorageProperties properties){
		return S3Presigner.builder()
				.endpointOverride(URI.create(properties.endpoint()))
				.region(Region.of(properties.region()))
				.credentialsProvider(orderExportCredentials(properties))
				.build();
	}

	private static AwsCredentialsProvider orderExportCredentials(OrderExportStorageProperties properties){
		return () -> AwsBasicCredentials.create(properties.keyId(), properties.applicationKey());
	}

	@Bean
	OrderExportStorage orderExportStorage(S3Client orderExportS3Client, S3Presigner orderExportS3Presigner,
	                                      OrderExportStorageProperties properties){
		return new B2OrderExportStorage(orderExportS3Client, orderExportS3Presigner, properties.bucket(),
				properties.downloadTtl());
	}

	@Bean
	OrderExportFileWriter orderExportFileWriter(){
		return new FormatOrderExportFileWriter(new FastExcelOrderExportFileWriter(), new CsvOrderExportFileWriter());
	}

	@Bean
	OrderExportJobStore orderExportJobStore(StringRedisTemplate stringRedisTemplate, JsonManager jsonManager,
	                                        @Value("${app.analytics.export.order.job-key}") String jobKeyPrefix,
	                                        @Value("${app.analytics.export.order.active-key}") String activeKeyPrefix,
	                                        @Value("${app.analytics.export.order.stream-key}") String streamKey,
	                                        @Value("${app.analytics.export.order.active-ttl}") Duration activeTtl){
		return new OrderExportJobStore(stringRedisTemplate, jsonManager, jobKeyPrefix, activeKeyPrefix, streamKey,
				activeTtl);
	}

	@Bean
	OrderExportNotifier orderExportNotifier(StringRedisTemplate stringRedisTemplate, JsonManager jsonManager,
	                                        @Value("${app.notification.stream.staff.key}") String streamKeyPrefix){
		return new RedisOrderExportNotifier(stringRedisTemplate, jsonManager, streamKeyPrefix);
	}

	@Bean
	OrderExportCreateGateway orderExportCreateGateway(OrderExportJobStore orderExportJobStore){
		return new RedisOrderExportCreateGateway(orderExportJobStore);
	}

	@Bean
	OrderExportCreateUseCase orderExportCreateUseCase(OrderExportCreateGateway orderExportCreateGateway,
	                                                  IdGenerator idGenerator, Clock clock){
		return new DefaultOrderExportCreateUseCase(orderExportCreateGateway, idGenerator, clock);
	}

	@Bean
	OrderExportGenerateGateway orderExportGenerateGateway(OrderExportJobStore orderExportJobStore){
		return new RedisOrderExportGenerateGateway(orderExportJobStore);
	}

	@Bean
	OrderExportRowGateway orderExportRowGateway(AnalyticStore analyticStore){
		return new ClickHouseOrderExportRowGateway(analyticStore);
	}

	@Bean
	OrderExportGenerateUseCase orderExportGenerateUseCase(OrderExportGenerateGateway orderExportGenerateGateway,
	                                                      OrderExportRowGateway orderExportRowGateway,
	                                                      OrderExportFileWriter orderExportFileWriter,
	                                                      OrderExportStorage orderExportStorage,
	                                                      OrderExportNotifier orderExportNotifier, Clock clock){
		return new DefaultOrderExportGenerateUseCase(orderExportGenerateGateway, orderExportRowGateway,
				orderExportFileWriter, orderExportStorage, orderExportNotifier, clock);
	}

	@Bean
	OrderExportDownloadGateway orderExportDownloadGateway(OrderExportJobStore orderExportJobStore){
		return new RedisOrderExportDownloadGateway(orderExportJobStore);
	}

	@Bean
	OrderExportDownloadUseCase orderExportDownloadUseCase(OrderExportDownloadGateway orderExportDownloadGateway,
	                                                      OrderExportStorage orderExportStorage, Clock clock){
		return new DefaultOrderExportDownloadUseCase(orderExportDownloadGateway, orderExportStorage, clock);
	}

	@Bean
	PromotionExportStorage promotionExportStorage(S3Client orderExportS3Client, S3Presigner orderExportS3Presigner,
	                                              OrderExportStorageProperties properties){
		return new B2PromotionExportStorage(orderExportS3Client, orderExportS3Presigner, properties.bucket(),
				properties.downloadTtl());
	}

	@Bean
	PromotionExportFileWriter promotionExportFileWriter(){
		return new FormatPromotionExportFileWriter(new FastExcelPromotionExportFileWriter(),
				new CsvPromotionExportFileWriter());
	}

	@Bean
	PromotionExportJobStore promotionExportJobStore(StringRedisTemplate stringRedisTemplate, JsonManager jsonManager,
	                                                @Value("${app.analytics.export.promotion.job-key}") String jobKeyPrefix,
	                                                @Value("${app.analytics.export.promotion.active-key}") String activeKeyPrefix,
	                                                @Value("${app.analytics.export.promotion.stream-key}") String streamKey,
	                                                @Value("${app.analytics.export.promotion.active-ttl}") Duration activeTtl){
		return new PromotionExportJobStore(stringRedisTemplate, jsonManager, jobKeyPrefix, activeKeyPrefix,
				streamKey, activeTtl);
	}

	@Bean
	PromotionExportNotifier promotionExportNotifier(StringRedisTemplate stringRedisTemplate, JsonManager jsonManager,
	                                                @Value("${app.notification.stream.staff.key}") String streamKeyPrefix){
		return new RedisPromotionExportNotifier(stringRedisTemplate, jsonManager, streamKeyPrefix);
	}

	@Bean
	PromotionExportCreateGateway promotionExportCreateGateway(PromotionExportJobStore promotionExportJobStore){
		return new RedisPromotionExportCreateGateway(promotionExportJobStore);
	}

	@Bean
	PromotionExportCreateUseCase promotionExportCreateUseCase(PromotionExportCreateGateway promotionExportCreateGateway,
	                                                          IdGenerator idGenerator, Clock clock){
		return new DefaultPromotionExportCreateUseCase(promotionExportCreateGateway, idGenerator, clock);
	}

	@Bean
	PromotionExportGenerateGateway promotionExportGenerateGateway(PromotionExportJobStore promotionExportJobStore){
		return new RedisPromotionExportGenerateGateway(promotionExportJobStore);
	}

	@Bean
	PromotionExportRowGateway promotionExportRowGateway(AnalyticStore analyticStore){
		return new ClickHousePromotionExportRowGateway(analyticStore);
	}

	@Bean
	PromotionExportGenerateUseCase promotionExportGenerateUseCase(PromotionExportGenerateGateway promotionExportGenerateGateway,
	                                                              PromotionExportRowGateway promotionExportRowGateway,
	                                                              PromotionExportFileWriter promotionExportFileWriter,
	                                                              PromotionExportStorage promotionExportStorage,
	                                                              PromotionExportNotifier promotionExportNotifier,
	                                                              Clock clock){
		return new DefaultPromotionExportGenerateUseCase(promotionExportGenerateGateway, promotionExportRowGateway,
				promotionExportFileWriter, promotionExportStorage, promotionExportNotifier, clock);
	}

	@Bean
	PromotionExportDownloadGateway promotionExportDownloadGateway(PromotionExportJobStore promotionExportJobStore){
		return new RedisPromotionExportDownloadGateway(promotionExportJobStore);
	}

	@Bean
	PromotionExportDownloadUseCase promotionExportDownloadUseCase(PromotionExportDownloadGateway promotionExportDownloadGateway,
	                                                              PromotionExportStorage promotionExportStorage,
	                                                              Clock clock){
		return new DefaultPromotionExportDownloadUseCase(promotionExportDownloadGateway, promotionExportStorage,
				clock);
	}

}

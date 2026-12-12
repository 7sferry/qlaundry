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
import com.ferry.analytics.core.export.create.DefaultExportCreator;
import com.ferry.analytics.core.export.create.ExportCreateGateway;
import com.ferry.analytics.core.export.create.ExportCreator;
import com.ferry.analytics.core.export.create.order.DefaultOrderExportCreateUseCase;
import com.ferry.analytics.core.export.create.order.OrderExportCreateUseCase;
import com.ferry.analytics.core.export.create.promotion.DefaultPromotionExportCreateUseCase;
import com.ferry.analytics.core.export.create.promotion.PromotionExportCreateUseCase;
import com.ferry.analytics.core.export.download.DefaultExportDownloadUseCase;
import com.ferry.analytics.core.export.download.ExportDownloadGateway;
import com.ferry.analytics.core.export.download.ExportDownloadUseCase;
import com.ferry.analytics.core.export.generate.DefaultExportGenerateUseCase;
import com.ferry.analytics.core.export.generate.ExportGenerateGateway;
import com.ferry.analytics.core.export.generate.ExportGenerateUseCase;
import com.ferry.analytics.core.export.generate.ExportRowGateway;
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
import com.ferry.analytics.core.tools.ExportFileWriter;
import com.ferry.analytics.core.tools.ExportNotifier;
import com.ferry.analytics.core.tools.ExportStorage;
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
import com.ferry.analytics.gateway.export.B2ExportStorage;
import com.ferry.analytics.gateway.export.ClickHouseOrderExportSource;
import com.ferry.analytics.gateway.export.ClickHousePromotionExportSource;
import com.ferry.analytics.gateway.export.CsvExportFileWriter;
import com.ferry.analytics.gateway.export.ExportJobStore;
import com.ferry.analytics.gateway.export.ExportKeys;
import com.ferry.analytics.gateway.export.FastExcelExportFileWriter;
import com.ferry.analytics.gateway.export.FormatExportFileWriter;
import com.ferry.analytics.gateway.export.KindExportRowGateway;
import com.ferry.analytics.gateway.export.RedisExportCreateGateway;
import com.ferry.analytics.gateway.export.RedisExportDownloadGateway;
import com.ferry.analytics.gateway.export.RedisExportGenerateGateway;
import com.ferry.analytics.gateway.export.RedisExportNotifier;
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
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on September 2026    *
 ************************/

@Configuration
@Lazy
@EnableConfigurationProperties(ExportStorageProperties.class)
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
	S3Client exportS3Client(ExportStorageProperties properties){
		return S3Client.builder()
				.endpointOverride(URI.create(properties.endpoint()))
				.region(Region.of(properties.region()))
				.credentialsProvider(exportCredentials(properties))
				.requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
				.responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
				.build();
	}

	@Bean
	S3Presigner exportS3Presigner(ExportStorageProperties properties){
		return S3Presigner.builder()
				.endpointOverride(URI.create(properties.endpoint()))
				.region(Region.of(properties.region()))
				.credentialsProvider(exportCredentials(properties))
				.build();
	}

	private static AwsCredentialsProvider exportCredentials(ExportStorageProperties properties){
		return () -> AwsBasicCredentials.create(properties.keyId(), properties.applicationKey());
	}

	@Bean
	ExportStorage exportStorage(S3Client exportS3Client, S3Presigner exportS3Presigner,
	                            ExportStorageProperties properties){
		return new B2ExportStorage(exportS3Client, exportS3Presigner, properties.bucket(), properties.downloadTtl());
	}

	@Bean
	ExportFileWriter exportFileWriter(){
		return new FormatExportFileWriter(new FastExcelExportFileWriter(), new CsvExportFileWriter());
	}

	@Bean
	ExportJobStore exportJobStore(StringRedisTemplate stringRedisTemplate, JsonManager jsonManager,
	                              @Value("${app.analytics.export.stream-key}") String streamKey,
	                              @Value("${app.analytics.export.job-key}") String jobKeyPrefix,
	                              @Value("${app.analytics.export.active-key}") String activeKeyPrefix,
	                              @Value("${app.analytics.export.active-ttl}") Duration activeTtl){
		return new ExportJobStore(stringRedisTemplate, jsonManager,
				new ExportKeys(streamKey, jobKeyPrefix, activeKeyPrefix, activeTtl));
	}

	@Bean
	ExportNotifier exportNotifier(StringRedisTemplate stringRedisTemplate, JsonManager jsonManager,
	                              @Value("${app.notification.stream.staff.key}") String streamKeyPrefix){
		return new RedisExportNotifier(stringRedisTemplate, jsonManager, streamKeyPrefix);
	}

	@Bean
	ExportCreateGateway exportCreateGateway(ExportJobStore exportJobStore){
		return new RedisExportCreateGateway(exportJobStore);
	}

	@Bean
	ExportCreator exportCreator(ExportCreateGateway exportCreateGateway, IdGenerator idGenerator, Clock clock){
		return new DefaultExportCreator(exportCreateGateway, idGenerator, clock);
	}

	@Bean
	OrderExportCreateUseCase orderExportCreateUseCase(ExportCreator exportCreator){
		return new DefaultOrderExportCreateUseCase(exportCreator);
	}

	@Bean
	PromotionExportCreateUseCase promotionExportCreateUseCase(ExportCreator exportCreator){
		return new DefaultPromotionExportCreateUseCase(exportCreator);
	}

	@Bean
	ExportGenerateGateway exportGenerateGateway(ExportJobStore exportJobStore){
		return new RedisExportGenerateGateway(exportJobStore);
	}

	@Bean
	ExportRowGateway exportRowGateway(AnalyticStore analyticStore){
		return new KindExportRowGateway(List.of(new ClickHouseOrderExportSource(analyticStore),
				new ClickHousePromotionExportSource(analyticStore)));
	}

	@Bean
	ExportGenerateUseCase exportGenerateUseCase(ExportGenerateGateway exportGenerateGateway,
	                                            ExportRowGateway exportRowGateway, ExportFileWriter exportFileWriter,
	                                            ExportStorage exportStorage, ExportNotifier exportNotifier,
	                                            Clock clock){
		return new DefaultExportGenerateUseCase(exportGenerateGateway, exportRowGateway, exportFileWriter,
				exportStorage, exportNotifier, clock);
	}

	@Bean
	ExportDownloadGateway exportDownloadGateway(ExportJobStore exportJobStore){
		return new RedisExportDownloadGateway(exportJobStore);
	}

	@Bean
	ExportDownloadUseCase exportDownloadUseCase(ExportDownloadGateway exportDownloadGateway,
	                                            ExportStorage exportStorage, Clock clock){
		return new DefaultExportDownloadUseCase(exportDownloadGateway, exportStorage, clock);
	}

}

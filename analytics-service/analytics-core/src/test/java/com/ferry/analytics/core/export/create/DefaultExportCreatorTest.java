package com.ferry.analytics.core.export.create;

import com.ferry.analytics.domain.common.exception.ExportConflictException;
import com.ferry.analytics.domain.common.exception.InvalidAnalyticStateException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportStatus;
import com.ferry.analytics.domain.export.OrderExportFilter;
import com.ferry.analytics.domain.export.PromotionExportFilter;
import com.ferry.analytics.domain.staff.StaffRole;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import com.ferry.utils.generator.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultExportCreatorTest{

	private static final String TENANT_ID = "01TENANTMELATILAUNDRY0000";
	private static final String STAFF_ID = "01STAFFYUSUFHAKIM00000000";
	private static final String EXPORT_ID = "01EXPORTDECEMBERWEEKONE00";
	private static final Instant NOW = Instant.parse("2026-12-07T03:15:00Z");
	private static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

	@Mock
	ExportCreateGateway gateway;
	@Mock
	IdGenerator idGenerator;
	@Captor
	ArgumentCaptor<Export> exportCaptor;

	DefaultExportCreator creator;

	@BeforeEach
	void givenTheClockAtTheRequestTime(){
		creator = new DefaultExportCreator(gateway, idGenerator, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenEndDateBeforeStartDate_thenRejectsTheRangeAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.ORDER,
						LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 1), null, null, OrderExportFilter.none()))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("The export start date must not be after its end date"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnOrderRangeOfThreeHundredSixtySevenDays_thenRejectsTheRangeAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.ORDER,
						LocalDate.of(2025, 12, 1), LocalDate.of(2026, 12, 2), null, null, OrderExportFilter.none()))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("An order export can cover at most 366 days"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAPromotionRangeOfThreeHundredSixtySevenDays_thenRejectsTheRangeNamingThePromotionExport(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.PROMOTION,
						LocalDate.of(2025, 12, 1), LocalDate.of(2026, 12, 2), null, null, new PromotionExportFilter()))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("A promotion export can cover at most 366 days"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenARangeOfExactlyThreeHundredSixtySixDays_thenQueuesTheExport(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(Export.class));

		Export created = creator.create(principal, ExportKind.ORDER, LocalDate.of(2025, 12, 2),
				LocalDate.of(2026, 12, 2), null, null, OrderExportFilter.none());

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> softly.then(exportCaptor.getValue()).isEqualTo(created));
	}

	@Test
	void givenAnOrderExportOfTheStaffStillRunning_thenThrowsConflictAndQueuesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(false).given(gateway).reserve(any(Export.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.ORDER,
						LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null, OrderExportFilter.none()))
				.isInstanceOf(ExportConflictException.class)
				.hasMessage("You already have an order export running. You will be notified when it is done."));

		then(gateway).should().reserve(any(Export.class));
		then(gateway).shouldHaveNoMoreInteractions();
	}

	@Test
	void givenAPromotionExportOfTheStaffStillRunning_thenThrowsConflictNamingThePromotionExport(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(false).given(gateway).reserve(any(Export.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.PROMOTION,
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null, new PromotionExportFilter()))
				.isInstanceOf(ExportConflictException.class)
				.hasMessage("You already have a promotion export running. You will be notified when it is done."));

		then(gateway).should().reserve(any(Export.class));
		then(gateway).shouldHaveNoMoreInteractions();
	}

	@Test
	void givenAFreeSlot_thenSavesAndQueuesAPendingOrderExportInTheTenantZone(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Yusuf Hakim")
				.tenantId(TENANT_ID)
				.timeZone(JAKARTA)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(Export.class));

		Export created = creator.create(principal, ExportKind.ORDER, LocalDate.of(2026, 12, 1),
				LocalDate.of(2026, 12, 7), null, null, OrderExportFilter.none());

		then(gateway).should().save(exportCaptor.capture());
		then(gateway).should().enqueue(exportCaptor.getValue());
		Export saved = exportCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(saved.exportId()).isEqualTo(EXPORT_ID);
			softly.then(saved.kind()).isEqualTo(ExportKind.ORDER);
			softly.then(saved.tenantId()).isEqualTo(TENANT_ID);
			softly.then(saved.staffId()).isEqualTo(STAFF_ID);
			softly.then(saved.staffName()).isEqualTo("Yusuf Hakim");
			softly.then(saved.status()).isEqualTo(ExportStatus.PENDING);
			softly.then(saved.attempts()).isZero();
			softly.then(saved.format()).isEqualTo(ExportFormat.XLSX);
			softly.then(saved.delimiter()).isEqualTo(ExportDelimiter.COMMA);
			softly.then(saved.filter()).isEqualTo(OrderExportFilter.none());
			softly.then(saved.fromInstant()).isEqualTo(Instant.parse("2026-11-30T17:00:00Z"));
			softly.then(saved.toExclusiveInstant()).isEqualTo(Instant.parse("2026-12-07T17:00:00Z"));
			softly.then(saved.requestedAt()).isEqualTo(NOW);
			softly.then(saved.expiresAt()).isEqualTo(Instant.parse("2026-12-08T03:15:00Z"));
			softly.then(saved.fileName()).isEqualTo("orders-2026-12-01-to-2026-12-07.xlsx");
			softly.then(created).isEqualTo(saved);
		});
	}

	@Test
	void givenTwoServices_thenQueuesAnOrderExportFilteredToThoseServices(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.timeZone(JAKARTA)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(Export.class));

		creator.create(principal, ExportKind.ORDER, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null,
				new OrderExportFilter(List.of("01SVCWASHANDIRON00000000", "01SVCBEDCOVER00000000000")));

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> softly.then(exportCaptor.getValue().filter())
				.isEqualTo(new OrderExportFilter(List.of("01SVCWASHANDIRON00000000", "01SVCBEDCOVER00000000000"))));
	}

	@Test
	void givenAnOrderFilterOnAPromotionExport_thenRejectsTheExportAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.PROMOTION,
						LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null,
						new OrderExportFilter(List.of("01SVCWASHANDIRON00000000"))))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("The export filter does not match its kind"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenACsvRequestSeparatedByTabs_thenQueuesATabSeparatedCsvExport(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Yusuf Hakim")
				.tenantId(TENANT_ID)
				.timeZone(JAKARTA)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(Export.class));

		creator.create(principal, ExportKind.ORDER, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7),
				ExportFormat.CSV, ExportDelimiter.TAB, OrderExportFilter.none());

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().format()).isEqualTo(ExportFormat.CSV);
			softly.then(exportCaptor.getValue().delimiter()).isEqualTo(ExportDelimiter.TAB);
			softly.then(exportCaptor.getValue().objectKey()).isEqualTo("report/" + TENANT_ID + '/' + EXPORT_ID + ".csv");
			softly.then(exportCaptor.getValue().fileName()).isEqualTo("orders-2026-12-01-to-2026-12-07.csv");
		});
	}

	@Test
	void givenAPromotionRequest_thenQueuesAPromotionExportNamedAfterTheRange(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Yusuf Hakim")
				.tenantId(TENANT_ID)
				.timeZone(JAKARTA)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(Export.class));

		creator.create(principal, ExportKind.PROMOTION, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
				ExportFormat.CSV, null, new PromotionExportFilter());

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().kind()).isEqualTo(ExportKind.PROMOTION);
			softly.then(exportCaptor.getValue().filter()).isEqualTo(new PromotionExportFilter());
			softly.then(exportCaptor.getValue().fileName()).isEqualTo("promotions-2026-11-01-to-2026-11-30.csv");
		});
	}

	@Test
	void givenTheQueueIsUnreachable_thenReleasesTheSlotAndRethrows(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(Export.class));
		willThrow(new IllegalStateException("redis down")).given(gateway).enqueue(any(Export.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> creator.create(principal, ExportKind.ORDER,
						LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null, OrderExportFilter.none()))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("redis down"));

		then(gateway).should().release(exportCaptor.capture());
		thenSoftly(softly -> softly.then(exportCaptor.getValue().exportId()).isEqualTo(EXPORT_ID));
	}
}

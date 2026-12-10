package com.ferry.analytics.core.export.order.create;

import com.ferry.analytics.domain.common.exception.InvalidAnalyticStateException;
import com.ferry.analytics.domain.common.exception.OrderExportConflictException;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportDelimiter;
import com.ferry.analytics.domain.export.OrderExportFormat;
import com.ferry.analytics.domain.export.OrderExportStatus;
import com.ferry.analytics.domain.staff.StaffRole;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import com.ferry.utils.generator.IdGenerator;
import jakarta.validation.ConstraintViolationException;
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
class DefaultOrderExportCreateUseCaseTest{

	private static final String TENANT_ID = "01TENANTMELATILAUNDRY0000";
	private static final String STAFF_ID = "01STAFFYUSUFHAKIM00000000";
	private static final String EXPORT_ID = "01EXPORTDECEMBERWEEKONE00";
	private static final Instant NOW = Instant.parse("2026-12-07T03:15:00Z");
	private static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

	@Mock
	OrderExportCreateGateway gateway;
	@Mock
	IdGenerator idGenerator;
	@Mock
	OrderExportCreatePresenter presenter;
	@Captor
	ArgumentCaptor<OrderExport> exportCaptor;
	@Captor
	ArgumentCaptor<OrderExportCreateResponse> responseCaptor;

	DefaultOrderExportCreateUseCase useCase;

	@BeforeEach
	void givenTheClockAtTheRequestTime(){
		useCase = new DefaultOrderExportCreateUseCase(gateway, idGenerator, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenNoStartDate_thenThrowsConstraintViolationAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new OrderExportCreateRequest(null, LocalDate.of(2026, 12, 7), null, null), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenEndDateBeforeStartDate_thenRejectsTheRangeAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new OrderExportCreateRequest(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 1), null, null), principal,
						presenter))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("The export start date must not be after its end date"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenARangeOfThreeHundredSixtySevenDays_thenRejectsTheRangeAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new OrderExportCreateRequest(LocalDate.of(2025, 12, 1), LocalDate.of(2026, 12, 2), null, null), principal,
						presenter))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("An order export can cover at most 366 days"));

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
		willReturn(true).given(gateway).reserve(any(OrderExport.class));

		useCase.execute(new OrderExportCreateRequest(LocalDate.of(2025, 12, 2), LocalDate.of(2026, 12, 2), null, null), principal,
				presenter);

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().from()).isEqualTo(LocalDate.of(2025, 12, 2));
			softly.then(exportCaptor.getValue().to()).isEqualTo(LocalDate.of(2026, 12, 2));
		});
	}

	@Test
	void givenAnExportOfTheStaffStillRunning_thenThrowsConflictAndQueuesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(false).given(gateway).reserve(any(OrderExport.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new OrderExportCreateRequest(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null), principal,
						presenter))
				.isInstanceOf(OrderExportConflictException.class)
				.hasMessage("You already have an order export running. You will be notified when it is done."));

		then(gateway).should().reserve(any(OrderExport.class));
		then(gateway).shouldHaveNoMoreInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenAFreeSlot_thenSavesAndQueuesAPendingExportInTheTenantZone(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Yusuf Hakim")
				.tenantId(TENANT_ID)
				.timeZone(JAKARTA)
				.role(StaffRole.STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(OrderExport.class));

		useCase.execute(new OrderExportCreateRequest(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null),
				principal, presenter);

		then(gateway).should().save(exportCaptor.capture());
		then(gateway).should().enqueue(exportCaptor.getValue());
		then(presenter).should().present(responseCaptor.capture());
		OrderExport saved = exportCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(saved.exportId()).isEqualTo(EXPORT_ID);
			softly.then(saved.tenantId()).isEqualTo(TENANT_ID);
			softly.then(saved.staffId()).isEqualTo(STAFF_ID);
			softly.then(saved.staffName()).isEqualTo("Yusuf Hakim");
			softly.then(saved.status()).isEqualTo(OrderExportStatus.PENDING);
			softly.then(saved.attempts()).isZero();
			softly.then(saved.format()).isEqualTo(OrderExportFormat.XLSX);
			softly.then(saved.delimiter()).isEqualTo(OrderExportDelimiter.COMMA);
			softly.then(saved.fromInstant()).isEqualTo(Instant.parse("2026-11-30T17:00:00Z"));
			softly.then(saved.toExclusiveInstant()).isEqualTo(Instant.parse("2026-12-07T17:00:00Z"));
			softly.then(saved.requestedAt()).isEqualTo(NOW);
			softly.then(saved.expiresAt()).isEqualTo(Instant.parse("2026-12-08T03:15:00Z"));
			softly.then(responseCaptor.getValue().export()).isEqualTo(saved);
		});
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
		willReturn(true).given(gateway).reserve(any(OrderExport.class));

		useCase.execute(new OrderExportCreateRequest(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7),
				OrderExportFormat.CSV, OrderExportDelimiter.TAB), principal, presenter);

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().format()).isEqualTo(OrderExportFormat.CSV);
			softly.then(exportCaptor.getValue().delimiter()).isEqualTo(OrderExportDelimiter.TAB);
			softly.then(exportCaptor.getValue().objectKey()).isEqualTo("report/" + TENANT_ID + '/' + EXPORT_ID + ".csv");
			softly.then(exportCaptor.getValue().fileName()).isEqualTo("orders-2026-12-01-to-2026-12-07.csv");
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
		willReturn(true).given(gateway).reserve(any(OrderExport.class));
		willThrow(new IllegalStateException("redis down")).given(gateway).enqueue(any(OrderExport.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new OrderExportCreateRequest(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7), null, null), principal,
						presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("redis down"));

		then(gateway).should().release(exportCaptor.capture());
		thenSoftly(softly -> softly.then(exportCaptor.getValue().exportId()).isEqualTo(EXPORT_ID));
		then(presenter).shouldHaveNoInteractions();
	}
}

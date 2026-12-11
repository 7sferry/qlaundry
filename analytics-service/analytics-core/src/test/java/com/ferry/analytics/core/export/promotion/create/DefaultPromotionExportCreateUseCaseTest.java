package com.ferry.analytics.core.export.promotion.create;

import com.ferry.analytics.domain.common.exception.InvalidAnalyticStateException;
import com.ferry.analytics.domain.common.exception.PromotionExportConflictException;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportDelimiter;
import com.ferry.analytics.domain.export.PromotionExportFormat;
import com.ferry.analytics.domain.export.PromotionExportStatus;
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
import static org.mockito.Mockito.never;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultPromotionExportCreateUseCaseTest{

	private static final String TENANT_ID = "01TENANTANGGREKLAUNDRY000";
	private static final String STAFF_ID = "01STAFFNADIAPUSPITA000000";
	private static final String EXPORT_ID = "01PROMOEXPORTNOVEMBER0000";
	private static final Instant NOW = Instant.parse("2026-12-09T06:40:00Z");
	private static final ZoneId JAYAPURA = ZoneId.of("Asia/Jayapura");

	@Mock
	PromotionExportCreateGateway gateway;
	@Mock
	IdGenerator idGenerator;
	@Mock
	PromotionExportCreatePresenter presenter;
	@Captor
	ArgumentCaptor<PromotionExport> exportCaptor;
	@Captor
	ArgumentCaptor<PromotionExportCreateResponse> responseCaptor;

	DefaultPromotionExportCreateUseCase useCase;

	@BeforeEach
	void givenTheClockAtTheRequestTime(){
		useCase = new DefaultPromotionExportCreateUseCase(gateway, idGenerator, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenNoEndDate_thenThrowsConstraintViolationAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new PromotionExportCreateRequest(LocalDate.of(2026, 11, 1), null, null, null), principal,
						presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenEndDateBeforeStartDate_thenRejectsTheRangeAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new PromotionExportCreateRequest(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 2), null,
								null), principal, presenter))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("The export start date must not be after its end date"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenARangeLongerThanAYear_thenRejectsTheRangeAndReservesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new PromotionExportCreateRequest(LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 2), null,
								null), principal, presenter))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("A promotion export can cover at most 366 days"));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAPromotionExportOfTheStaffStillRunning_thenThrowsConflictAndQueuesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(false).given(gateway).reserve(any(PromotionExport.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new PromotionExportCreateRequest(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null,
								null), principal, presenter))
				.isInstanceOf(PromotionExportConflictException.class)
				.hasMessage("You already have a promotion export running. You will be notified when it is done."));

		then(gateway).should().reserve(any(PromotionExport.class));
		then(gateway).shouldHaveNoMoreInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenAFreeSlot_thenSavesAndQueuesAPendingExportInTheTenantZone(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Nadia Puspita")
				.tenantId(TENANT_ID)
				.timeZone(JAYAPURA)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(PromotionExport.class));

		useCase.execute(new PromotionExportCreateRequest(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null,
				null), principal, presenter);

		then(gateway).should().save(exportCaptor.capture());
		then(gateway).should().enqueue(exportCaptor.getValue());
		then(presenter).should().present(responseCaptor.capture());
		PromotionExport saved = exportCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(saved.exportId()).isEqualTo(EXPORT_ID);
			softly.then(saved.tenantId()).isEqualTo(TENANT_ID);
			softly.then(saved.staffId()).isEqualTo(STAFF_ID);
			softly.then(saved.staffName()).isEqualTo("Nadia Puspita");
			softly.then(saved.status()).isEqualTo(PromotionExportStatus.PENDING);
			softly.then(saved.attempts()).isZero();
			softly.then(saved.format()).isEqualTo(PromotionExportFormat.XLSX);
			softly.then(saved.delimiter()).isEqualTo(PromotionExportDelimiter.COMMA);
			softly.then(saved.fromInstant()).isEqualTo(Instant.parse("2026-10-31T15:00:00Z"));
			softly.then(saved.toExclusiveInstant()).isEqualTo(Instant.parse("2026-11-30T15:00:00Z"));
			softly.then(saved.requestedAt()).isEqualTo(NOW);
			softly.then(saved.expiresAt()).isEqualTo(Instant.parse("2026-12-10T06:40:00Z"));
			softly.then(saved.fileName()).isEqualTo("promotions-2026-11-01-to-2026-11-30.xlsx");
			softly.then(responseCaptor.getValue().export()).isEqualTo(saved);
		});
	}

	@Test
	void givenACommaSeparatedCsvRequest_thenQueuesACsvExport(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Nadia Puspita")
				.tenantId(TENANT_ID)
				.timeZone(JAYAPURA)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(PromotionExport.class));

		useCase.execute(new PromotionExportCreateRequest(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
				PromotionExportFormat.CSV, PromotionExportDelimiter.COMMA), principal, presenter);

		then(gateway).should().enqueue(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().format()).isEqualTo(PromotionExportFormat.CSV);
			softly.then(exportCaptor.getValue().delimiter()).isEqualTo(PromotionExportDelimiter.COMMA);
			softly.then(exportCaptor.getValue().objectKey()).isEqualTo("report/" + TENANT_ID + '/' + EXPORT_ID +
					".csv");
			softly.then(exportCaptor.getValue().fileName()).isEqualTo("promotions-2026-10-01-to-2026-10-31.csv");
		});
	}

	@Test
	void givenTheJobCannotBeSaved_thenReleasesTheSlotAndRethrows(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(EXPORT_ID).given(idGenerator).generateId();
		willReturn(true).given(gateway).reserve(any(PromotionExport.class));
		willThrow(new IllegalStateException("redis timeout")).given(gateway).save(any(PromotionExport.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(
						new PromotionExportCreateRequest(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null,
								null), principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("redis timeout"));

		then(gateway).should().release(exportCaptor.capture());
		then(gateway).should(never()).enqueue(any(PromotionExport.class));
		thenSoftly(softly -> softly.then(exportCaptor.getValue().exportId()).isEqualTo(EXPORT_ID));
		then(presenter).shouldHaveNoInteractions();
	}
}

package com.ferry.analytics.core.export.promotion.download;

import com.ferry.analytics.core.tools.PromotionExportStorage;
import com.ferry.analytics.domain.common.exception.PromotionExportConflictException;
import com.ferry.analytics.domain.common.exception.PromotionExportNotFoundException;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportDelimiter;
import com.ferry.analytics.domain.export.PromotionExportDownload;
import com.ferry.analytics.domain.export.PromotionExportFormat;
import com.ferry.analytics.domain.staff.StaffRole;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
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
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultPromotionExportDownloadUseCaseTest{

	private static final String TENANT_ID = "01TENANTMAWARBERSIH000000";
	private static final String STAFF_ID = "01STAFFGILANGRAMADHAN0000";
	private static final String EXPORT_ID = "01PROMOEXPORTQUARTERTHREE";
	private static final Instant REQUESTED_AT = Instant.parse("2026-12-03T02:00:00Z");
	private static final Instant NOW = Instant.parse("2026-12-03T05:45:00Z");
	private static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

	@Mock
	PromotionExportDownloadGateway gateway;
	@Mock
	PromotionExportStorage storage;
	@Mock
	PromotionExportDownloadPresenter presenter;
	@Captor
	ArgumentCaptor<PromotionExportDownloadResponse> responseCaptor;

	DefaultPromotionExportDownloadUseCase useCase;

	@BeforeEach
	void givenTheClockAFewHoursAfterTheRequest(){
		useCase = new DefaultPromotionExportDownloadUseCase(gateway, storage, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenBlankExportId_thenThrowsConstraintViolation(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportDownloadRequest("  "), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnUnknownJob_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		willReturn(Optional.empty()).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(PromotionExportNotFoundException.class)
				.hasMessage("Promotion export not found or expired"));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportOfAnotherTenant_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId("01TENANTSEROJALAUNDRY0000")
				.role(StaffRole.SUPER_STAFF)
				.build();
		PromotionExport ready = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Gilang Ramadhan",
						LocalDate.of(2026, 7, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
						PromotionExportDelimiter.COMMA, JAKARTA, REQUESTED_AT)
				.start()
				.ready(14, REQUESTED_AT.plusSeconds(3));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(PromotionExportNotFoundException.class));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportPastItsLifetime_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		Instant twoDaysAgo = REQUESTED_AT.minusSeconds(172_800);
		PromotionExport stale = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Gilang Ramadhan",
						LocalDate.of(2026, 7, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
						PromotionExportDelimiter.COMMA, JAKARTA, twoDaysAgo)
				.start()
				.ready(14, twoDaysAgo.plusSeconds(3));
		willReturn(Optional.of(stale)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(PromotionExportNotFoundException.class));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAFailedExport_thenThrowsConflict(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		PromotionExport failed = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Gilang Ramadhan",
						LocalDate.of(2026, 7, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
						PromotionExportDelimiter.COMMA, JAKARTA, REQUESTED_AT)
				.start()
				.fail(REQUESTED_AT.plusSeconds(2));
		willReturn(Optional.of(failed)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(PromotionExportConflictException.class)
				.hasMessage("This promotion export failed. Start a new one."));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAPendingExport_thenThrowsConflict(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		PromotionExport pending = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Gilang Ramadhan",
				LocalDate.of(2026, 7, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
				PromotionExportDelimiter.COMMA, JAKARTA, REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(PromotionExportConflictException.class)
				.hasMessage("This promotion export is not ready yet."));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenItsOwnReadyExport_thenPresentsASignedDownloadNamedAfterTheRange(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		PromotionExport ready = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Gilang Ramadhan",
						LocalDate.of(2026, 7, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.CSV,
						PromotionExportDelimiter.TAB, JAKARTA, REQUESTED_AT)
				.start()
				.ready(14, REQUESTED_AT.plusSeconds(3));
		PromotionExportDownload download = new PromotionExportDownload("https://b2.example/promo.csv?sig=q3",
				NOW.plusSeconds(600));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);
		willReturn(download).given(storage).presignDownload("report/" + TENANT_ID + '/' + EXPORT_ID + ".csv",
				"promotions-2026-07-01-to-2026-09-30.csv", "text/csv; charset=UTF-8");

		useCase.execute(new PromotionExportDownloadRequest(EXPORT_ID), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().download()).isEqualTo(download);
			softly.then(responseCaptor.getValue().export().rowCount()).isEqualTo(14);
		});
	}
}

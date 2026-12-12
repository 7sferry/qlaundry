package com.ferry.analytics.core.export.download;

import com.ferry.analytics.core.tools.ExportStorage;
import com.ferry.analytics.domain.common.exception.ExportConflictException;
import com.ferry.analytics.domain.common.exception.ExportNotFoundException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportDownload;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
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
class DefaultExportDownloadUseCaseTest{

	private static final String TENANT_ID = "01TENANTCEMPAKALAUNDRY000";
	private static final String STAFF_ID = "01STAFFDEWIANGGRAINI00000";
	private static final String EXPORT_ID = "01EXPORTOCTOBERHALF000000";
	private static final Instant REQUESTED_AT = Instant.parse("2026-12-05T08:00:00Z");
	private static final Instant NOW = Instant.parse("2026-12-05T10:30:00Z");
	private static final ZoneId MAKASSAR = ZoneId.of("Asia/Makassar");

	@Mock
	ExportDownloadGateway gateway;
	@Mock
	ExportStorage storage;
	@Mock
	ExportDownloadPresenter presenter;
	@Captor
	ArgumentCaptor<ExportDownloadResponse> responseCaptor;

	DefaultExportDownloadUseCase useCase;

	@BeforeEach
	void givenTheClockTwoHoursAfterTheRequest(){
		useCase = new DefaultExportDownloadUseCase(gateway, storage, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenBlankExportId_thenThrowsConstraintViolation(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, ""), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnUnknownOrExpiredJob_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(Optional.empty()).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, EXPORT_ID), principal, presenter))
				.isInstanceOf(ExportNotFoundException.class)
				.hasMessage("Order export not found or expired"));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAPromotionExportIdOnTheOrderDownload_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Export promotion = Export.request(EXPORT_ID, ExportKind.PROMOTION, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(7, REQUESTED_AT.plusSeconds(3));
		willReturn(Optional.of(promotion)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, EXPORT_ID), principal, presenter))
				.isInstanceOf(ExportNotFoundException.class)
				.hasMessage("Order export not found or expired"));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAnotherStaffsExport_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId("01STAFFRIZKYFIRMANSYAH000")
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		Export ready = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(340, REQUESTED_AT.plusSeconds(9));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, EXPORT_ID), principal, presenter))
				.isInstanceOf(ExportNotFoundException.class));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportPastItsLifetime_thenThrowsNotFound(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Instant yesterday = REQUESTED_AT.minusSeconds(86_400);
		Export stale = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, MAKASSAR, yesterday)
				.start()
				.ready(340, yesterday.plusSeconds(9));
		willReturn(Optional.of(stale)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, EXPORT_ID), principal, presenter))
				.isInstanceOf(ExportNotFoundException.class));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAFailedOrderExport_thenThrowsConflict(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Export failed = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, MAKASSAR, REQUESTED_AT)
				.start()
				.fail(REQUESTED_AT.plusSeconds(4));
		willReturn(Optional.of(failed)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, EXPORT_ID), principal, presenter))
				.isInstanceOf(ExportConflictException.class)
				.hasMessage("This order export failed. Start a new one."));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAPromotionExportStillRunning_thenThrowsConflictNamingThePromotionExport(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Export running = Export.request(EXPORT_ID, ExportKind.PROMOTION, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, MAKASSAR, REQUESTED_AT)
				.start();
		willReturn(Optional.of(running)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportDownloadRequest(ExportKind.PROMOTION, EXPORT_ID), principal,
								presenter))
				.isInstanceOf(ExportConflictException.class)
				.hasMessage("This promotion export is not ready yet."));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenItsOwnReadyExport_thenPresentsASignedDownload(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Export ready = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(340, REQUESTED_AT.plusSeconds(9));
		ExportDownload download = new ExportDownload("https://b2.example/report.xlsx?sig=abc", NOW.plusSeconds(600));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);
		willReturn(download).given(storage).presignDownload(ready);

		useCase.execute(new ExportDownloadRequest(ExportKind.ORDER, EXPORT_ID), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().download()).isEqualTo(download);
			softly.then(responseCaptor.getValue().export().rowCount()).isEqualTo(340);
			softly.then(responseCaptor.getValue().export().fileName()).isEqualTo("orders-2026-10-01-to-2026-10-15.xlsx");
		});
	}

	@Test
	void givenItsOwnReadyPromotionCsvExport_thenPresentsASignedCsvDownload(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Export ready = Export.request(EXPORT_ID, ExportKind.PROMOTION, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), ExportFormat.CSV,
						ExportDelimiter.TAB, null, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(9, REQUESTED_AT.plusSeconds(2));
		ExportDownload download = new ExportDownload("https://b2.example/report.csv?sig=xyz", NOW.plusSeconds(600));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);
		willReturn(download).given(storage).presignDownload(ready);

		useCase.execute(new ExportDownloadRequest(ExportKind.PROMOTION, EXPORT_ID), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().download()).isEqualTo(download);
			softly.then(responseCaptor.getValue().export().fileName())
					.isEqualTo("promotions-2026-09-01-to-2026-09-30.csv");
		});
	}
}

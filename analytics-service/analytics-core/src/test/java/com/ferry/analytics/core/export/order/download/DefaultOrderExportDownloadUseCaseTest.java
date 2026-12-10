package com.ferry.analytics.core.export.order.download;

import com.ferry.analytics.core.tools.OrderExportStorage;
import com.ferry.analytics.domain.common.exception.OrderExportConflictException;
import com.ferry.analytics.domain.common.exception.OrderExportNotFoundException;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportDelimiter;
import com.ferry.analytics.domain.export.OrderExportDownload;
import com.ferry.analytics.domain.export.OrderExportFormat;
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
class DefaultOrderExportDownloadUseCaseTest{

	private static final String TENANT_ID = "01TENANTCEMPAKALAUNDRY000";
	private static final String STAFF_ID = "01STAFFDEWIANGGRAINI00000";
	private static final String EXPORT_ID = "01EXPORTOCTOBERHALF000000";
	private static final Instant REQUESTED_AT = Instant.parse("2026-12-05T08:00:00Z");
	private static final Instant NOW = Instant.parse("2026-12-05T10:30:00Z");
	private static final ZoneId MAKASSAR = ZoneId.of("Asia/Makassar");

	@Mock
	OrderExportDownloadGateway gateway;
	@Mock
	OrderExportStorage storage;
	@Mock
	OrderExportDownloadPresenter presenter;
	@Captor
	ArgumentCaptor<OrderExportDownloadResponse> responseCaptor;

	DefaultOrderExportDownloadUseCase useCase;

	@BeforeEach
	void givenTheClockTwoHoursAfterTheRequest(){
		useCase = new DefaultOrderExportDownloadUseCase(gateway, storage, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenBlankExportId_thenThrowsConstraintViolation(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderExportDownloadRequest(""), principal, presenter))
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
						useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(OrderExportNotFoundException.class)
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
		OrderExport ready = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), OrderExportFormat.XLSX,
						OrderExportDelimiter.COMMA, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(340, REQUESTED_AT.plusSeconds(9));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(OrderExportNotFoundException.class));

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
		OrderExport stale = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), OrderExportFormat.XLSX,
						OrderExportDelimiter.COMMA, MAKASSAR, yesterday)
				.start()
				.ready(340, yesterday.plusSeconds(9));
		willReturn(Optional.of(stale)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(OrderExportNotFoundException.class));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAFailedExport_thenThrowsConflict(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderExport failed = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), OrderExportFormat.XLSX,
						OrderExportDelimiter.COMMA, MAKASSAR, REQUESTED_AT)
				.start()
				.fail(REQUESTED_AT.plusSeconds(4));
		willReturn(Optional.of(failed)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(OrderExportConflictException.class)
				.hasMessage("This order export failed. Start a new one."));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportStillRunning_thenThrowsConflict(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderExport running = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), OrderExportFormat.XLSX,
						OrderExportDelimiter.COMMA, MAKASSAR, REQUESTED_AT)
				.start();
		willReturn(Optional.of(running)).given(gateway).find(EXPORT_ID);

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter))
				.isInstanceOf(OrderExportConflictException.class)
				.hasMessage("This order export is not ready yet."));

		then(storage).shouldHaveNoInteractions();
	}

	@Test
	void givenItsOwnReadyExport_thenPresentsASignedDownloadNamedAfterTheRange(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderExport ready = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), OrderExportFormat.XLSX,
						OrderExportDelimiter.COMMA, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(340, REQUESTED_AT.plusSeconds(9));
		OrderExportDownload download = new OrderExportDownload("https://b2.example/report.xlsx?sig=abc",
				NOW.plusSeconds(600));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);
		willReturn(download).given(storage).presignDownload("report/" + TENANT_ID + '/' + EXPORT_ID + ".xlsx",
				"orders-2026-10-01-to-2026-10-15.xlsx",
				"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

		useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().download()).isEqualTo(download);
			softly.then(responseCaptor.getValue().export().rowCount()).isEqualTo(340);
		});
	}

	@Test
	void givenItsOwnReadyCsvExport_thenPresentsASignedCsvDownload(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderExport ready = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Dewi Anggraini",
						LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), OrderExportFormat.CSV,
						OrderExportDelimiter.TAB, MAKASSAR, REQUESTED_AT)
				.start()
				.ready(1_204, REQUESTED_AT.plusSeconds(15));
		OrderExportDownload download = new OrderExportDownload("https://b2.example/report.csv?sig=xyz",
				NOW.plusSeconds(600));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);
		willReturn(download).given(storage).presignDownload("report/" + TENANT_ID + '/' + EXPORT_ID + ".csv",
				"orders-2026-09-01-to-2026-09-30.csv", "text/csv; charset=UTF-8");

		useCase.execute(new OrderExportDownloadRequest(EXPORT_ID), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().download()).isEqualTo(download);
			softly.then(responseCaptor.getValue().export().rowCount()).isEqualTo(1_204);
		});
	}
}

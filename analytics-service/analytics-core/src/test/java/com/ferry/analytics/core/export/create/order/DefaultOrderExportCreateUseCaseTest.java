package com.ferry.analytics.core.export.create.order;

import com.ferry.analytics.core.export.create.ExportCreator;
import com.ferry.analytics.domain.common.exception.ExportConflictException;
import com.ferry.analytics.domain.common.exception.InvalidAnalyticStateException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.OrderExportFilter;
import com.ferry.analytics.domain.staff.StaffRole;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultOrderExportCreateUseCaseTest{

	private static final String TENANT_ID = "01TENANTKENANGALAUNDRY000";
	private static final String STAFF_ID = "01STAFFRATNASARI000000000";
	private static final String EXPORT_ID = "01EXPORTNOVEMBERORDERS000";
	private static final ZoneId MAKASSAR = ZoneId.of("Asia/Makassar");

	@Mock
	ExportCreator creator;
	@Mock
	OrderExportCreatePresenter presenter;
	@Captor
	ArgumentCaptor<OrderExportCreateResponse> responseCaptor;
	@InjectMocks
	DefaultOrderExportCreateUseCase useCase;

	@Test
	void givenNoStartDate_thenThrowsConstraintViolationAndCreatesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new OrderExportCreateRequest(null,
						LocalDate.of(2026, 11, 30), null, null, null), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(creator).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenABlankServiceId_thenRejectsTheExportAndCreatesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new OrderExportCreateRequest(
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null,
						Arrays.asList("01SVCEXPRESSWASH00000000", " ")), principal, presenter))
				.isInstanceOf(InvalidAnalyticStateException.class)
				.hasMessage("Service ids must not be blank"));

		then(creator).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenNoServices_thenCreatesAnOrderExportOfEveryServiceAndPresentsIt(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Ratna Sari")
				.tenantId(TENANT_ID)
				.timeZone(MAKASSAR)
				.role(StaffRole.STAFF)
				.build();
		Export created = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Ratna Sari",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null, null, MAKASSAR,
				Instant.parse("2026-12-01T02:00:00Z"));
		willReturn(created).given(creator).create(principal, ExportKind.ORDER, LocalDate.of(2026, 11, 1),
				LocalDate.of(2026, 11, 30), null, null, OrderExportFilter.none());

		useCase.execute(new OrderExportCreateRequest(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null,
				null, null), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().export()).isEqualTo(created);
			softly.then(responseCaptor.getValue().serviceIds()).isEmpty();
		});
	}

	@Test
	void givenTwoServicesAndACsvFormat_thenCreatesAFilteredCsvExportAndPresentsTheServices(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Ratna Sari")
				.tenantId(TENANT_ID)
				.timeZone(MAKASSAR)
				.role(StaffRole.SUPER_STAFF)
				.build();
		OrderExportFilter filter = new OrderExportFilter(List.of("01SVCEXPRESSWASH00000000",
				"01SVCDRYCLEANSUIT0000000"));
		Export created = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Ratna Sari",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.CSV, ExportDelimiter.TAB, filter,
				MAKASSAR, Instant.parse("2026-12-01T02:00:00Z"));
		willReturn(created).given(creator).create(principal, ExportKind.ORDER, LocalDate.of(2026, 11, 1),
				LocalDate.of(2026, 11, 30), ExportFormat.CSV, ExportDelimiter.TAB, filter);

		useCase.execute(new OrderExportCreateRequest(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
				ExportFormat.CSV, ExportDelimiter.TAB, List.of(" 01SVCEXPRESSWASH00000000", "01SVCDRYCLEANSUIT0000000",
				"01SVCEXPRESSWASH00000000")), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().export()).isEqualTo(created);
			softly.then(responseCaptor.getValue().serviceIds())
					.containsExactly("01SVCEXPRESSWASH00000000", "01SVCDRYCLEANSUIT0000000");
		});
	}

	@Test
	void givenAnOrderExportStillRunning_thenPassesTheConflictOnAndPresentsNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willThrow(new ExportConflictException("You already have an order export running.")).given(creator)
				.create(principal, ExportKind.ORDER, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null,
						OrderExportFilter.none());

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new OrderExportCreateRequest(
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null, null), principal, presenter))
				.isInstanceOf(ExportConflictException.class)
				.hasMessage("You already have an order export running."));

		then(presenter).shouldHaveNoInteractions();
	}
}

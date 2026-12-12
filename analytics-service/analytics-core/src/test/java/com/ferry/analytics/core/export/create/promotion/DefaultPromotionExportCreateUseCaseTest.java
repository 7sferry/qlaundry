package com.ferry.analytics.core.export.create.promotion;

import com.ferry.analytics.core.export.create.ExportCreator;
import com.ferry.analytics.domain.common.exception.ExportConflictException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.PromotionExportFilter;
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

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultPromotionExportCreateUseCaseTest{

	private static final String TENANT_ID = "01TENANTCEMPAKALAUNDRY000";
	private static final String STAFF_ID = "01STAFFBAYUPRATAMA0000000";
	private static final String EXPORT_ID = "01EXPORTPROMOOCTOBER00000";
	private static final ZoneId JAYAPURA = ZoneId.of("Asia/Jayapura");

	@Mock
	ExportCreator creator;
	@Mock
	PromotionExportCreatePresenter presenter;
	@Captor
	ArgumentCaptor<PromotionExportCreateResponse> responseCaptor;
	@InjectMocks
	DefaultPromotionExportCreateUseCase useCase;

	@Test
	void givenNoEndDate_thenThrowsConstraintViolationAndCreatesNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new PromotionExportCreateRequest(
						LocalDate.of(2026, 10, 1), null, null, null), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(creator).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenARange_thenCreatesAPromotionExportAndPresentsIt(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.fullName("Bayu Pratama")
				.tenantId(TENANT_ID)
				.timeZone(JAYAPURA)
				.role(StaffRole.STAFF)
				.build();
		Export created = Export.request(EXPORT_ID, ExportKind.PROMOTION, TENANT_ID, STAFF_ID, "Bayu Pratama",
				LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), ExportFormat.CSV, null,
				new PromotionExportFilter(), JAYAPURA, Instant.parse("2026-11-02T00:30:00Z"));
		willReturn(created).given(creator).create(principal, ExportKind.PROMOTION, LocalDate.of(2026, 10, 1),
				LocalDate.of(2026, 10, 31), ExportFormat.CSV, null, new PromotionExportFilter());

		useCase.execute(new PromotionExportCreateRequest(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
				ExportFormat.CSV, null), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().export()).isEqualTo(created));
	}

	@Test
	void givenAPromotionExportStillRunning_thenPassesTheConflictOnAndPresentsNothing(){
		AnalyticsAuthPrincipal principal = AnalyticsAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willThrow(new ExportConflictException("You already have a promotion export running.")).given(creator)
				.create(principal, ExportKind.PROMOTION, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), null,
						null, new PromotionExportFilter());

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(new PromotionExportCreateRequest(
						LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), null, null), principal, presenter))
				.isInstanceOf(ExportConflictException.class)
				.hasMessage("You already have a promotion export running."));

		then(presenter).shouldHaveNoInteractions();
	}
}

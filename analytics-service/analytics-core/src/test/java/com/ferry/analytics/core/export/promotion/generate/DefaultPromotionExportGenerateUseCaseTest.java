package com.ferry.analytics.core.export.promotion.generate;

import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.PromotionExportFile;
import com.ferry.analytics.core.tools.PromotionExportFileWriter;
import com.ferry.analytics.core.tools.PromotionExportNotifier;
import com.ferry.analytics.core.tools.PromotionExportStorage;
import com.ferry.analytics.domain.common.exception.AnalyticsStoreException;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportDelimiter;
import com.ferry.analytics.domain.export.PromotionExportFormat;
import com.ferry.analytics.domain.export.PromotionExportRow;
import com.ferry.analytics.domain.export.PromotionExportStatus;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Consumer;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultPromotionExportGenerateUseCaseTest{

	private static final String TENANT_ID = "01TENANTTERATAIWANGI00000";
	private static final String STAFF_ID = "01STAFFINDAHKUSUMA0000000";
	private static final String EXPORT_ID = "01PROMOEXPORTSEPTEMBER000";
	private static final Instant REQUESTED_AT = Instant.parse("2026-12-04T09:10:00Z");
	private static final Instant NOW = Instant.parse("2026-12-04T09:10:05Z");
	private static final Path FILE = Path.of("promotion-export-test.xlsx");
	private static final String XLSX_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
	private static final PromotionExportRow MERDEKA = PromotionExportRow.builder()
			.code("MERDEKA17")
			.name("Promo Kemerdekaan")
			.type("PERCENTAGE")
			.active(true)
			.combinable(false)
			.usageLimit(100)
			.startAt(Instant.parse("2026-08-10T17:00:00Z"))
			.endAt(Instant.parse("2026-08-31T17:00:00Z"))
			.redemptions(42)
			.discount(BigDecimal.valueOf(315000))
			.revenue(BigDecimal.valueOf(2835000))
			.build();
	private static final PromotionExportRow ONGKIR = PromotionExportRow.builder()
			.code("GRATISONGKIR")
			.name("Free Delivery")
			.type("FIXED_AMOUNT")
			.active(false)
			.combinable(true)
			.startAt(Instant.parse("2026-09-01T00:00:00Z"))
			.endAt(Instant.parse("2026-09-15T00:00:00Z"))
			.build();

	@Mock
	PromotionExportGenerateGateway gateway;
	@Mock
	PromotionExportRowGateway rowGateway;
	@Mock
	PromotionExportFileWriter fileWriter;
	@Mock
	PromotionExportFile file;
	@Mock
	PromotionExportStorage storage;
	@Mock
	PromotionExportNotifier notifier;
	@Mock
	PromotionExportGeneratePresenter presenter;
	@Captor
	ArgumentCaptor<PromotionExport> exportCaptor;
	@Captor
	ArgumentCaptor<PromotionExportGenerateResponse> responseCaptor;

	DefaultPromotionExportGenerateUseCase useCase;

	@BeforeEach
	void givenTheClockFiveSecondsAfterTheRequest(){
		useCase = new DefaultPromotionExportGenerateUseCase(gateway, rowGateway, fileWriter, storage, notifier,
				Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenBlankExportId_thenThrowsConstraintViolation(){
		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new PromotionExportGenerateRequest(""), presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnUnknownExport_thenSkipsWithoutWriting(){
		willReturn(Optional.empty()).given(gateway).find(EXPORT_ID);

		useCase.execute(new PromotionExportGenerateRequest(EXPORT_ID), presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.SKIPPED);
			softly.then(responseCaptor.getValue().exportId()).isEqualTo(EXPORT_ID);
		});
		then(fileWriter).shouldHaveNoInteractions();
		then(notifier).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportThatAlreadyFailed_thenSkipsTheRedelivery(){
		PromotionExport failed = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Indah Kusuma",
						LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
						PromotionExportDelimiter.COMMA, ZoneId.of("Asia/Makassar"), REQUESTED_AT)
				.start()
				.fail(REQUESTED_AT.plusSeconds(1));
		willReturn(Optional.of(failed)).given(gateway).find(EXPORT_ID);

		useCase.execute(new PromotionExportGenerateRequest(EXPORT_ID), presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.SKIPPED));
		then(gateway).should().find(EXPORT_ID);
		then(gateway).shouldHaveNoMoreInteractions();
		then(fileWriter).shouldHaveNoInteractions();
		then(notifier).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportThatCrashedThreeTimes_thenMarksItFailedAndTellsTheStaff(){
		PromotionExport crashed = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Indah Kusuma",
						LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
						PromotionExportDelimiter.COMMA, ZoneId.of("Asia/Makassar"), REQUESTED_AT)
				.start()
				.start()
				.start();
		willReturn(Optional.of(crashed)).given(gateway).find(EXPORT_ID);

		useCase.execute(new PromotionExportGenerateRequest(EXPORT_ID), presenter);

		then(gateway).should().save(exportCaptor.capture());
		then(gateway).should().release(exportCaptor.getValue());
		then(notifier).should().failed(exportCaptor.getValue());
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().status()).isEqualTo(PromotionExportStatus.FAILED);
			softly.then(exportCaptor.getValue().finishedAt()).isEqualTo(NOW);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.FAILED);
			softly.then(responseCaptor.getValue().reason()).isEqualTo("Gave up after 3 attempts");
		});
		then(fileWriter).shouldHaveNoInteractions();
	}

	@Test
	void givenPromotionsInTheRange_thenWritesUploadsAndTellsTheStaffItIsReady(){
		PromotionExport pending = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Indah Kusuma",
				LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.XLSX,
				PromotionExportDelimiter.COMMA, ZoneId.of("Asia/Makassar"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(file).given(fileWriter).open(any(PromotionExport.class));
		willAnswer(invocation -> {
			Consumer<PromotionExportRow> consumer = invocation.getArgument(1);
			consumer.accept(MERDEKA);
			consumer.accept(ONGKIR);
			return null;
		}).given(rowGateway).streamRows(any(PromotionExport.class), any(Consumer.class));
		willReturn(FILE).given(file).finish();

		useCase.execute(new PromotionExportGenerateRequest(EXPORT_ID), presenter);

		then(file).should().append(MERDEKA);
		then(file).should().append(ONGKIR);
		then(file).should().close();
		then(storage).should().upload("report/" + TENANT_ID + '/' + EXPORT_ID + ".xlsx", FILE, XLSX_TYPE);
		then(gateway).should(times(2)).save(exportCaptor.capture());
		PromotionExport running = exportCaptor.getAllValues().get(0);
		PromotionExport ready = exportCaptor.getAllValues().get(1);
		then(gateway).should().release(ready);
		then(notifier).should().ready(ready);
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(running.status()).isEqualTo(PromotionExportStatus.RUNNING);
			softly.then(running.attempts()).isEqualTo(1);
			softly.then(ready.status()).isEqualTo(PromotionExportStatus.READY);
			softly.then(ready.rowCount()).isEqualTo(2);
			softly.then(ready.finishedAt()).isEqualTo(NOW);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.READY);
		});
	}

	@Test
	void givenTheStoreFailsMidStream_thenMarksTheExportFailedWithoutUploading(){
		PromotionExport pending = PromotionExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Indah Kusuma",
				LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 30), PromotionExportFormat.CSV,
				PromotionExportDelimiter.TAB, ZoneId.of("Asia/Makassar"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(file).given(fileWriter).open(any(PromotionExport.class));
		willThrow(new AnalyticsStoreException("ClickHouse is unreachable", null))
				.given(rowGateway).streamRows(any(PromotionExport.class), any(Consumer.class));

		useCase.execute(new PromotionExportGenerateRequest(EXPORT_ID), presenter);

		then(file).should().close();
		then(storage).shouldHaveNoInteractions();
		then(gateway).should(times(2)).save(exportCaptor.capture());
		PromotionExport failed = exportCaptor.getAllValues().get(1);
		then(gateway).should().release(failed);
		then(notifier).should().failed(failed);
		then(notifier).shouldHaveNoMoreInteractions();
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(failed.status()).isEqualTo(PromotionExportStatus.FAILED);
			softly.then(failed.attempts()).isEqualTo(1);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.FAILED);
			softly.then(responseCaptor.getValue().reason()).isEqualTo("ClickHouse is unreachable");
		});
	}
}

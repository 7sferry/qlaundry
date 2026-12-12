package com.ferry.analytics.core.export.generate;

import com.ferry.analytics.core.export.generate.ExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.ExportFile;
import com.ferry.analytics.core.tools.ExportFileWriter;
import com.ferry.analytics.core.tools.ExportNotifier;
import com.ferry.analytics.core.tools.ExportStorage;
import com.ferry.analytics.domain.common.exception.ExportUnavailableException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportCell;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportRow;
import com.ferry.analytics.domain.export.ExportStatus;
import com.ferry.analytics.domain.export.OrderExportFilter;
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
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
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
class DefaultExportGenerateUseCaseTest{

	private static final String TENANT_ID = "01TENANTKENANGALAUNDRY000";
	private static final String STAFF_ID = "01STAFFLARASATI0000000000";
	private static final String EXPORT_ID = "01EXPORTNOVEMBERFULL00000";
	private static final Instant REQUESTED_AT = Instant.parse("2026-12-02T01:00:00Z");
	private static final Instant NOW = Instant.parse("2026-12-02T01:00:40Z");
	private static final Path FILE = Path.of("orders-export-test.xlsx");
	private static final List<String> ORDER_COLUMNS = List.of("Order number", "Customer", "Total");
	private static final List<String> PROMOTION_COLUMNS = List.of("Code", "Name", "Redemptions");
	private static final ExportRow ROW_ONE = ExportRow.of(ExportCell.text("INV-20261103-K2M8QA"),
			ExportCell.text("Sari Wulandari"), ExportCell.money(BigDecimal.valueOf(31500)));
	private static final ExportRow ROW_TWO = ExportRow.of(ExportCell.text("INV-20261117-T7R1BD"),
			ExportCell.text("Bima Pratama"), ExportCell.money(BigDecimal.valueOf(63000)));
	private static final ExportRow ROW_THREE = ExportRow.of(ExportCell.text("INV-20261128-Z9W4PL"),
			ExportCell.empty(), ExportCell.money(BigDecimal.valueOf(18000)));

	@Mock
	ExportGenerateGateway gateway;
	@Mock
	ExportRowGateway rowGateway;
	@Mock
	ExportFileWriter fileWriter;
	@Mock
	ExportFile file;
	@Mock
	ExportStorage storage;
	@Mock
	ExportNotifier notifier;
	@Mock
	ExportGeneratePresenter presenter;
	@Captor
	ArgumentCaptor<Export> exportCaptor;
	@Captor
	ArgumentCaptor<ExportGenerateResponse> responseCaptor;

	DefaultExportGenerateUseCase useCase;

	@BeforeEach
	void givenTheClockFortySecondsAfterTheRequest(){
		useCase = new DefaultExportGenerateUseCase(gateway, rowGateway, fileWriter, storage, notifier,
				Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenBlankExportId_thenThrowsConstraintViolation(){
		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new ExportGenerateRequest(" "), presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExpiredOrUnknownExport_thenSkipsWithoutWriting(){
		willReturn(Optional.empty()).given(gateway).find(EXPORT_ID);

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.SKIPPED);
			softly.then(responseCaptor.getValue().exportId()).isEqualTo(EXPORT_ID);
		});
		then(fileWriter).shouldHaveNoInteractions();
		then(notifier).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportThatIsAlreadyReady_thenSkipsTheRedelivery(){
		Export ready = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Larasati",
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, ZoneId.of("Asia/Jakarta"), REQUESTED_AT)
				.start()
				.ready(12, REQUESTED_AT.plusSeconds(20));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.SKIPPED));
		then(gateway).should().find(EXPORT_ID);
		then(gateway).shouldHaveNoMoreInteractions();
		then(fileWriter).shouldHaveNoInteractions();
		then(notifier).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportThatCrashedThreeTimes_thenMarksItFailedAndTellsTheStaff(){
		Export crashed = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Larasati",
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.XLSX,
						ExportDelimiter.COMMA, null, ZoneId.of("Asia/Jakarta"), REQUESTED_AT)
				.start()
				.start()
				.start();
		willReturn(Optional.of(crashed)).given(gateway).find(EXPORT_ID);

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(gateway).should().save(exportCaptor.capture());
		then(gateway).should().release(exportCaptor.getValue());
		then(notifier).should().failed(exportCaptor.getValue());
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().status()).isEqualTo(ExportStatus.FAILED);
			softly.then(exportCaptor.getValue().finishedAt()).isEqualTo(NOW);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.FAILED);
			softly.then(responseCaptor.getValue().reason()).isEqualTo("Gave up after 3 attempts");
		});
		then(fileWriter).shouldHaveNoInteractions();
	}

	@Test
	void givenOrdersInTheRange_thenWritesUploadsAndTellsTheStaffItIsReady(){
		Export pending = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.XLSX, ExportDelimiter.COMMA,
				null, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(ORDER_COLUMNS).given(rowGateway).columns(ExportKind.ORDER);
		willReturn(file).given(fileWriter).open(any(Export.class), anyList());
		willAnswer(invocation -> {
			Consumer<ExportRow> consumer = invocation.getArgument(1);
			consumer.accept(ROW_ONE);
			consumer.accept(ROW_TWO);
			return null;
		}).given(rowGateway).streamRows(any(Export.class), any(Consumer.class));
		willReturn(FILE).given(file).finish();

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(fileWriter).should().open(any(Export.class), eq(ORDER_COLUMNS));
		then(file).should().append(ROW_ONE);
		then(file).should().append(ROW_TWO);
		then(file).should().close();
		then(storage).should().upload(exportCaptor.capture(), eq(FILE));
		Export uploaded = exportCaptor.getValue();
		then(gateway).should(times(2)).save(exportCaptor.capture());
		Export running = exportCaptor.getAllValues().get(1);
		Export ready = exportCaptor.getAllValues().get(2);
		then(gateway).should().release(ready);
		then(notifier).should().ready(ready);
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(uploaded.objectKey()).isEqualTo("report/" + TENANT_ID + '/' + EXPORT_ID + ".xlsx");
			softly.then(running.status()).isEqualTo(ExportStatus.RUNNING);
			softly.then(running.attempts()).isEqualTo(1);
			softly.then(ready.status()).isEqualTo(ExportStatus.READY);
			softly.then(ready.rowCount()).isEqualTo(2);
			softly.then(ready.finishedAt()).isEqualTo(NOW);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.READY);
		});
	}

	@Test
	void givenAnOrderExportFilteredByService_thenStreamsRowsWithThatFilter(){
		OrderExportFilter filter = new OrderExportFilter(List.of("01SVCDRYCLEAN00000000000"));
		Export pending = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.XLSX, ExportDelimiter.COMMA,
				filter, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(ORDER_COLUMNS).given(rowGateway).columns(ExportKind.ORDER);
		willReturn(file).given(fileWriter).open(any(Export.class), anyList());
		willReturn(FILE).given(file).finish();

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(rowGateway).should().streamRows(exportCaptor.capture(), any(Consumer.class));
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().filter()).isEqualTo(filter);
			softly.then(responseCaptor.getValue().export().rowCount()).isZero();
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.READY);
		});
	}

	@Test
	void givenACsvExport_thenWritesEveryRowAndUploadsItAsCsv(){
		Path csv = Path.of("orders-export-test.csv");
		Export pending = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.CSV, ExportDelimiter.TAB,
				null, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(ORDER_COLUMNS).given(rowGateway).columns(ExportKind.ORDER);
		willReturn(file).given(fileWriter).open(any(Export.class), anyList());
		willAnswer(invocation -> {
			Consumer<ExportRow> consumer = invocation.getArgument(1);
			consumer.accept(ROW_ONE);
			consumer.accept(ROW_TWO);
			consumer.accept(ROW_THREE);
			return null;
		}).given(rowGateway).streamRows(any(Export.class), any(Consumer.class));
		willReturn(csv).given(file).finish();

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(file).should(times(3)).append(any(ExportRow.class));
		then(storage).should().upload(exportCaptor.capture(), eq(csv));
		then(notifier).should().ready(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getAllValues().get(0).objectKey())
					.isEqualTo("report/" + TENANT_ID + '/' + EXPORT_ID + ".csv");
			softly.then(exportCaptor.getAllValues().get(0).delimiter()).isEqualTo(ExportDelimiter.TAB);
			softly.then(exportCaptor.getAllValues().get(1).rowCount()).isEqualTo(3);
		});
	}

	@Test
	void givenAPromotionExport_thenWritesItWithThePromotionColumns(){
		Path promotions = Path.of("promotions-export-test.xlsx");
		Export pending = Export.request(EXPORT_ID, ExportKind.PROMOTION, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.XLSX, ExportDelimiter.COMMA,
				null, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		ExportRow promotion = ExportRow.of(ExportCell.text("HEMAT10"), ExportCell.text("Hemat 10%"),
				ExportCell.number(14));
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(PROMOTION_COLUMNS).given(rowGateway).columns(ExportKind.PROMOTION);
		willReturn(file).given(fileWriter).open(any(Export.class), anyList());
		willAnswer(invocation -> {
			Consumer<ExportRow> consumer = invocation.getArgument(1);
			consumer.accept(promotion);
			return null;
		}).given(rowGateway).streamRows(any(Export.class), any(Consumer.class));
		willReturn(promotions).given(file).finish();

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(fileWriter).should().open(exportCaptor.capture(), eq(PROMOTION_COLUMNS));
		then(file).should().append(promotion);
		then(notifier).should().ready(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getAllValues().get(0).kind()).isEqualTo(ExportKind.PROMOTION);
			softly.then(exportCaptor.getAllValues().get(1).rowCount()).isEqualTo(1);
		});
	}

	@Test
	void givenTheUploadFails_thenMarksTheExportFailedAndTellsTheStaff(){
		Export pending = Export.request(EXPORT_ID, ExportKind.ORDER, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), ExportFormat.XLSX, ExportDelimiter.COMMA,
				null, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(ORDER_COLUMNS).given(rowGateway).columns(ExportKind.ORDER);
		willReturn(file).given(fileWriter).open(any(Export.class), anyList());
		willReturn(FILE).given(file).finish();
		willThrow(new ExportUnavailableException(ExportKind.ORDER, "Could not upload the order export", null))
				.given(storage).upload(any(Export.class), any(Path.class));

		useCase.execute(new ExportGenerateRequest(EXPORT_ID), presenter);

		then(file).should().close();
		then(gateway).should(times(2)).save(exportCaptor.capture());
		Export failed = exportCaptor.getAllValues().get(1);
		then(gateway).should().release(failed);
		then(notifier).should().failed(failed);
		then(notifier).shouldHaveNoMoreInteractions();
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(failed.status()).isEqualTo(ExportStatus.FAILED);
			softly.then(failed.attempts()).isEqualTo(1);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.FAILED);
			softly.then(responseCaptor.getValue().reason()).isEqualTo("Could not upload the order export");
		});
	}
}

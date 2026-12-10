package com.ferry.analytics.core.export.order.generate;

import com.ferry.analytics.core.export.order.generate.OrderExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.OrderExportFile;
import com.ferry.analytics.core.tools.OrderExportFileWriter;
import com.ferry.analytics.core.tools.OrderExportNotifier;
import com.ferry.analytics.core.tools.OrderExportStorage;
import com.ferry.analytics.domain.common.exception.OrderExportUnavailableException;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportDelimiter;
import com.ferry.analytics.domain.export.OrderExportFormat;
import com.ferry.analytics.domain.export.OrderExportRow;
import com.ferry.analytics.domain.export.OrderExportStatus;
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
import static org.mockito.ArgumentMatchers.anyString;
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
class DefaultOrderExportGenerateUseCaseTest{

	private static final String TENANT_ID = "01TENANTKENANGALAUNDRY000";
	private static final String STAFF_ID = "01STAFFLARASATI0000000000";
	private static final String EXPORT_ID = "01EXPORTNOVEMBERFULL00000";
	private static final Instant REQUESTED_AT = Instant.parse("2026-12-02T01:00:00Z");
	private static final Instant NOW = Instant.parse("2026-12-02T01:00:40Z");
	private static final Path FILE = Path.of("orders-export-test.xlsx");
	private static final String XLSX_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
	private static final OrderExportRow ROW_ONE = OrderExportRow.builder()
			.orderNumber("INV-20261103-K2M8QA")
			.customerName("Sari Wulandari")
			.serviceName("Wash & Iron")
			.unit("KG")
			.unitPrice(BigDecimal.valueOf(9000))
			.quantity(1)
			.weightKg(3.5)
			.subtotal(BigDecimal.valueOf(31500))
			.discount(BigDecimal.ZERO)
			.totalPrice(BigDecimal.valueOf(31500))
			.priority("NORMAL")
			.status("COMPLETED")
			.createdAt(Instant.parse("2026-11-03T02:00:00Z"))
			.completedAt(Instant.parse("2026-11-04T09:00:00Z"))
			.build();
	private static final OrderExportRow ROW_TWO = OrderExportRow.builder()
			.orderNumber("INV-20261117-T7R1BD")
			.customerName("Bima Pratama")
			.serviceName("Bed Cover")
			.unit("ITEM")
			.unitPrice(BigDecimal.valueOf(35000))
			.quantity(2)
			.subtotal(BigDecimal.valueOf(70000))
			.discount(BigDecimal.valueOf(7000))
			.totalPrice(BigDecimal.valueOf(63000))
			.priority("EXPRESS")
			.status("CANCELLED")
			.promoCodes(List.of("HEMAT10"))
			.createdAt(Instant.parse("2026-11-17T05:30:00Z"))
			.build();
	private static final OrderExportRow ROW_THREE = ROW_ONE.toBuilder().orderNumber("INV-20261128-Z9W4PL").build();

	@Mock
	OrderExportGenerateGateway gateway;
	@Mock
	OrderExportRowGateway rowGateway;
	@Mock
	OrderExportFileWriter fileWriter;
	@Mock
	OrderExportFile file;
	@Mock
	OrderExportStorage storage;
	@Mock
	OrderExportNotifier notifier;
	@Mock
	OrderExportGeneratePresenter presenter;
	@Captor
	ArgumentCaptor<OrderExport> exportCaptor;
	@Captor
	ArgumentCaptor<OrderExportGenerateResponse> responseCaptor;

	DefaultOrderExportGenerateUseCase useCase;

	@BeforeEach
	void givenTheClockFortySecondsAfterTheRequest(){
		useCase = new DefaultOrderExportGenerateUseCase(gateway, rowGateway, fileWriter, storage, notifier,
				Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void givenBlankExportId_thenThrowsConstraintViolation(){
		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderExportGenerateRequest(" "), presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExpiredOrUnknownExport_thenSkipsWithoutWriting(){
		willReturn(Optional.empty()).given(gateway).find(EXPORT_ID);

		useCase.execute(new OrderExportGenerateRequest(EXPORT_ID), presenter);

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
		OrderExport ready = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Larasati",
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), OrderExportFormat.XLSX,
				OrderExportDelimiter.COMMA, ZoneId.of("Asia/Jakarta"), REQUESTED_AT)
				.start()
				.ready(12, REQUESTED_AT.plusSeconds(20));
		willReturn(Optional.of(ready)).given(gateway).find(EXPORT_ID);

		useCase.execute(new OrderExportGenerateRequest(EXPORT_ID), presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.SKIPPED));
		then(gateway).should().find(EXPORT_ID);
		then(gateway).shouldHaveNoMoreInteractions();
		then(fileWriter).shouldHaveNoInteractions();
		then(notifier).shouldHaveNoInteractions();
	}

	@Test
	void givenAnExportThatCrashedThreeTimes_thenMarksItFailedAndTellsTheStaff(){
		OrderExport crashed = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Larasati",
						LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), OrderExportFormat.XLSX,
				OrderExportDelimiter.COMMA, ZoneId.of("Asia/Jakarta"), REQUESTED_AT)
				.start()
				.start()
				.start();
		willReturn(Optional.of(crashed)).given(gateway).find(EXPORT_ID);

		useCase.execute(new OrderExportGenerateRequest(EXPORT_ID), presenter);

		then(gateway).should().save(exportCaptor.capture());
		then(gateway).should().release(exportCaptor.getValue());
		then(notifier).should().failed(exportCaptor.getValue());
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getValue().status()).isEqualTo(OrderExportStatus.FAILED);
			softly.then(exportCaptor.getValue().finishedAt()).isEqualTo(NOW);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.FAILED);
			softly.then(responseCaptor.getValue().reason()).isEqualTo("Gave up after 3 attempts");
		});
		then(fileWriter).shouldHaveNoInteractions();
	}

	@Test
	void givenOrdersInTheRange_thenWritesUploadsAndTellsTheStaffItIsReady(){
		OrderExport pending = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), OrderExportFormat.XLSX,
				OrderExportDelimiter.COMMA, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(file).given(fileWriter).open(any(OrderExport.class));
		willAnswer(invocation -> {
			Consumer<OrderExportRow> consumer = invocation.getArgument(1);
			consumer.accept(ROW_ONE);
			consumer.accept(ROW_TWO);
			return null;
		}).given(rowGateway).streamRows(any(OrderExport.class), any(Consumer.class));
		willReturn(FILE).given(file).finish();

		useCase.execute(new OrderExportGenerateRequest(EXPORT_ID), presenter);

		then(file).should().append(ROW_ONE);
		then(file).should().append(ROW_TWO);
		then(file).should().close();
		then(storage).should().upload("report/" + TENANT_ID + '/' + EXPORT_ID + ".xlsx", FILE, XLSX_TYPE);
		then(gateway).should(times(2)).save(exportCaptor.capture());
		OrderExport running = exportCaptor.getAllValues().get(0);
		OrderExport ready = exportCaptor.getAllValues().get(1);
		then(gateway).should().release(ready);
		then(notifier).should().ready(ready);
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(running.status()).isEqualTo(OrderExportStatus.RUNNING);
			softly.then(running.attempts()).isEqualTo(1);
			softly.then(ready.status()).isEqualTo(OrderExportStatus.READY);
			softly.then(ready.rowCount()).isEqualTo(2);
			softly.then(ready.finishedAt()).isEqualTo(NOW);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.READY);
		});
	}

	@Test
	void givenACsvExport_thenWritesEveryOrderAndUploadsItAsCsv(){
		Path csv = Path.of("orders-export-test.csv");
		OrderExport pending = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), OrderExportFormat.CSV,
				OrderExportDelimiter.TAB, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(file).given(fileWriter).open(any(OrderExport.class));
		willAnswer(invocation -> {
			Consumer<OrderExportRow> consumer = invocation.getArgument(1);
			consumer.accept(ROW_ONE);
			consumer.accept(ROW_TWO);
			consumer.accept(ROW_THREE);
			return null;
		}).given(rowGateway).streamRows(any(OrderExport.class), any(Consumer.class));
		willReturn(csv).given(file).finish();

		useCase.execute(new OrderExportGenerateRequest(EXPORT_ID), presenter);

		then(fileWriter).should().open(exportCaptor.capture());
		then(file).should(times(3)).append(any(OrderExportRow.class));
		then(storage).should().upload("report/" + TENANT_ID + '/' + EXPORT_ID + ".csv", csv,
				"text/csv; charset=UTF-8");
		then(notifier).should().ready(exportCaptor.capture());
		thenSoftly(softly -> {
			softly.then(exportCaptor.getAllValues().get(0).format()).isEqualTo(OrderExportFormat.CSV);
			softly.then(exportCaptor.getAllValues().get(0).delimiter()).isEqualTo(OrderExportDelimiter.TAB);
			softly.then(exportCaptor.getAllValues().get(1).rowCount()).isEqualTo(3);
		});
	}

	@Test
	void givenTheUploadFails_thenMarksTheExportFailedAndTellsTheStaff(){
		OrderExport pending = OrderExport.request(EXPORT_ID, TENANT_ID, STAFF_ID, "Larasati",
				LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), OrderExportFormat.XLSX,
				OrderExportDelimiter.COMMA, ZoneId.of("Asia/Jakarta"), REQUESTED_AT);
		willReturn(Optional.of(pending)).given(gateway).find(EXPORT_ID);
		willReturn(file).given(fileWriter).open(any(OrderExport.class));
		willReturn(FILE).given(file).finish();
		willThrow(new OrderExportUnavailableException("Could not upload the order export", null))
				.given(storage).upload(anyString(), any(Path.class), anyString());

		useCase.execute(new OrderExportGenerateRequest(EXPORT_ID), presenter);

		then(file).should().close();
		then(gateway).should(times(2)).save(exportCaptor.capture());
		OrderExport failed = exportCaptor.getAllValues().get(1);
		then(gateway).should().release(failed);
		then(notifier).should().failed(failed);
		then(notifier).shouldHaveNoMoreInteractions();
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(failed.status()).isEqualTo(OrderExportStatus.FAILED);
			softly.then(failed.attempts()).isEqualTo(1);
			softly.then(responseCaptor.getValue().outcome()).isEqualTo(Outcome.FAILED);
			softly.then(responseCaptor.getValue().reason()).isEqualTo("Could not upload the order export");
		});
	}
}

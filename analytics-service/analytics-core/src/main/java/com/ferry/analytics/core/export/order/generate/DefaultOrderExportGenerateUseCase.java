package com.ferry.analytics.core.export.order.generate;

import com.ferry.analytics.core.export.order.generate.OrderExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.OrderExportNotifier;
import com.ferry.analytics.core.tools.OrderExportStorage;
import com.ferry.analytics.core.tools.OrderExportWorkbook;
import com.ferry.analytics.core.tools.OrderExportWorkbookWriter;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportRow;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.util.Optional;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderExportGenerateUseCase implements OrderExportGenerateUseCase{
	private final OrderExportGenerateGateway gateway;
	private final OrderExportRowGateway rowGateway;
	private final OrderExportWorkbookWriter workbookWriter;
	private final OrderExportStorage storage;
	private final OrderExportNotifier notifier;
	private final Clock clock;
	private final int maxRows;

	@Override
	public void execute(OrderExportGenerateRequest request, OrderExportGeneratePresenter presenter){
		request.validate();
		Optional<OrderExport> found = gateway.find(request.exportId());
		if(found.isEmpty()){
			presenter.present(new OrderExportGenerateResponse(request.exportId(), Outcome.SKIPPED, null,
					"Export not found or expired"));
			return;
		}
		OrderExport export = found.get();
		if(export.finished()){
			presenter.present(new OrderExportGenerateResponse(export.exportId(), Outcome.SKIPPED, export,
					"Export already finished as " + export.status()));
			return;
		}
		if(export.exhausted()){
			fail(export, "Gave up after " + export.attempts() + " attempts", presenter);
			return;
		}
		OrderExport running = export.start();
		gateway.save(running);
		RowLimit rows;
		try{
			rows = write(running);
		}catch(RuntimeException e){
			fail(running, e.getMessage(), presenter);
			return;
		}
		OrderExport ready = running.ready(rows.count, rows.truncated, clock.instant());
		gateway.save(ready);
		gateway.release(ready);
		notifier.ready(ready);
		presenter.present(new OrderExportGenerateResponse(ready.exportId(), Outcome.READY, ready, null));
	}

	private RowLimit write(OrderExport export){
		try(OrderExportWorkbook workbook = workbookWriter.open(export)){
			RowLimit rows = new RowLimit(workbook, maxRows);
			rowGateway.streamRows(export, maxRows + 1, rows);
			storage.upload(export.objectKey(), workbook.finish());
			return rows;
		}
	}

	private void fail(OrderExport export, String reason, OrderExportGeneratePresenter presenter){
		OrderExport failed = export.fail(clock.instant());
		gateway.save(failed);
		gateway.release(failed);
		notifier.failed(failed);
		presenter.present(new OrderExportGenerateResponse(failed.exportId(), Outcome.FAILED, failed, reason));
	}

	private static final class RowLimit implements Consumer<OrderExportRow>{
		private final OrderExportWorkbook workbook;
		private final int maxRows;
		private long count;
		private boolean truncated;

		private RowLimit(OrderExportWorkbook workbook, int maxRows){
			this.workbook = workbook;
			this.maxRows = maxRows;
		}

		@Override
		public void accept(OrderExportRow row){
			if(count >= maxRows){
				truncated = true;
				return;
			}
			workbook.append(row);
			count++;
		}
	}
}

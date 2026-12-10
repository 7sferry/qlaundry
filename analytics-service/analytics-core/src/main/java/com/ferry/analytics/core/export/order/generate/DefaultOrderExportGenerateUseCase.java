package com.ferry.analytics.core.export.order.generate;

import com.ferry.analytics.core.export.order.generate.OrderExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.OrderExportFile;
import com.ferry.analytics.core.tools.OrderExportFileWriter;
import com.ferry.analytics.core.tools.OrderExportNotifier;
import com.ferry.analytics.core.tools.OrderExportStorage;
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
	private final OrderExportFileWriter fileWriter;
	private final OrderExportStorage storage;
	private final OrderExportNotifier notifier;
	private final Clock clock;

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
		long rows;
		try{
			rows = write(running);
		}catch(RuntimeException e){
			fail(running, e.getMessage(), presenter);
			return;
		}
		OrderExport ready = running.ready(rows, clock.instant());
		gateway.save(ready);
		gateway.release(ready);
		notifier.ready(ready);
		presenter.present(new OrderExportGenerateResponse(ready.exportId(), Outcome.READY, ready, null));
	}

	private long write(OrderExport export){
		try(OrderExportFile file = fileWriter.open(export)){
			RowCounter rows = new RowCounter(file);
			rowGateway.streamRows(export, rows);
			storage.upload(export.objectKey(), file.finish(), export.format().getContentType());
			return rows.count;
		}
	}

	private void fail(OrderExport export, String reason, OrderExportGeneratePresenter presenter){
		OrderExport failed = export.fail(clock.instant());
		gateway.save(failed);
		gateway.release(failed);
		notifier.failed(failed);
		presenter.present(new OrderExportGenerateResponse(failed.exportId(), Outcome.FAILED, failed, reason));
	}

	private static final class RowCounter implements Consumer<OrderExportRow>{
		private final OrderExportFile file;
		private long count;

		private RowCounter(OrderExportFile file){
			this.file = file;
		}

		@Override
		public void accept(OrderExportRow row){
			file.append(row);
			count++;
		}
	}
}

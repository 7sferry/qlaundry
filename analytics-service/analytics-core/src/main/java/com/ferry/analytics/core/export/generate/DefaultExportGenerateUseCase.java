package com.ferry.analytics.core.export.generate;

import com.ferry.analytics.core.export.generate.ExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.ExportFile;
import com.ferry.analytics.core.tools.ExportFileWriter;
import com.ferry.analytics.core.tools.ExportNotifier;
import com.ferry.analytics.core.tools.ExportStorage;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportRow;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.util.Optional;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultExportGenerateUseCase implements ExportGenerateUseCase{
	private final ExportGenerateGateway gateway;
	private final ExportRowGateway rowGateway;
	private final ExportFileWriter fileWriter;
	private final ExportStorage storage;
	private final ExportNotifier notifier;
	private final Clock clock;

	@Override
	public void execute(ExportGenerateRequest request, ExportGeneratePresenter presenter){
		request.validate();
		Optional<Export> found = gateway.find(request.exportId());
		if(found.isEmpty()){
			presenter.present(new ExportGenerateResponse(request.exportId(), Outcome.SKIPPED, null,
					"Export not found or expired"));
			return;
		}
		Export export = found.get();
		if(export.finished()){
			presenter.present(new ExportGenerateResponse(export.exportId(), Outcome.SKIPPED, export,
					"Export already finished as " + export.status()));
			return;
		}
		if(export.exhausted()){
			fail(export, "Gave up after " + export.attempts() + " attempts", presenter);
			return;
		}
		Export running = export.start();
		gateway.save(running);
		long rows;
		try{
			rows = write(running);
		}catch(RuntimeException e){
			fail(running, e.getMessage(), presenter);
			return;
		}
		Export ready = running.ready(rows, clock.instant());
		gateway.save(ready);
		gateway.release(ready);
		notifier.ready(ready);
		presenter.present(new ExportGenerateResponse(ready.exportId(), Outcome.READY, ready, null));
	}

	private long write(Export export){
		try(ExportFile file = fileWriter.open(export, rowGateway.columns(export.kind()))){
			RowCounter rows = new RowCounter(file);
			rowGateway.streamRows(export, rows);
			storage.upload(export, file.finish());
			return rows.count;
		}
	}

	private void fail(Export export, String reason, ExportGeneratePresenter presenter){
		Export failed = export.fail(clock.instant());
		gateway.save(failed);
		gateway.release(failed);
		notifier.failed(failed);
		presenter.present(new ExportGenerateResponse(failed.exportId(), Outcome.FAILED, failed, reason));
	}

	private static final class RowCounter implements Consumer<ExportRow>{
		private final ExportFile file;
		private long count;

		private RowCounter(ExportFile file){
			this.file = file;
		}

		@Override
		public void accept(ExportRow row){
			file.append(row);
			count++;
		}
	}
}

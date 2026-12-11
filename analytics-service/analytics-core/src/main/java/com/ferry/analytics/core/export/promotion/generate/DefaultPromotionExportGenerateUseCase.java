package com.ferry.analytics.core.export.promotion.generate;

import com.ferry.analytics.core.export.promotion.generate.PromotionExportGenerateResponse.Outcome;
import com.ferry.analytics.core.tools.PromotionExportFile;
import com.ferry.analytics.core.tools.PromotionExportFileWriter;
import com.ferry.analytics.core.tools.PromotionExportNotifier;
import com.ferry.analytics.core.tools.PromotionExportStorage;
import com.ferry.analytics.domain.export.PromotionExport;
import com.ferry.analytics.domain.export.PromotionExportRow;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.util.Optional;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultPromotionExportGenerateUseCase implements PromotionExportGenerateUseCase{
	private final PromotionExportGenerateGateway gateway;
	private final PromotionExportRowGateway rowGateway;
	private final PromotionExportFileWriter fileWriter;
	private final PromotionExportStorage storage;
	private final PromotionExportNotifier notifier;
	private final Clock clock;

	@Override
	public void execute(PromotionExportGenerateRequest request, PromotionExportGeneratePresenter presenter){
		request.validate();
		Optional<PromotionExport> found = gateway.find(request.exportId());
		if(found.isEmpty()){
			presenter.present(new PromotionExportGenerateResponse(request.exportId(), Outcome.SKIPPED, null,
					"Export not found or expired"));
			return;
		}
		PromotionExport export = found.get();
		if(export.finished()){
			presenter.present(new PromotionExportGenerateResponse(export.exportId(), Outcome.SKIPPED, export,
					"Export already finished as " + export.status()));
			return;
		}
		if(export.exhausted()){
			fail(export, "Gave up after " + export.attempts() + " attempts", presenter);
			return;
		}
		PromotionExport running = export.start();
		gateway.save(running);
		long rows;
		try{
			rows = write(running);
		}catch(RuntimeException e){
			fail(running, e.getMessage(), presenter);
			return;
		}
		PromotionExport ready = running.ready(rows, clock.instant());
		gateway.save(ready);
		gateway.release(ready);
		notifier.ready(ready);
		presenter.present(new PromotionExportGenerateResponse(ready.exportId(), Outcome.READY, ready, null));
	}

	private long write(PromotionExport export){
		try(PromotionExportFile file = fileWriter.open(export)){
			RowCounter rows = new RowCounter(file);
			rowGateway.streamRows(export, rows);
			storage.upload(export.objectKey(), file.finish(), export.format().getContentType());
			return rows.count;
		}
	}

	private void fail(PromotionExport export, String reason, PromotionExportGeneratePresenter presenter){
		PromotionExport failed = export.fail(clock.instant());
		gateway.save(failed);
		gateway.release(failed);
		notifier.failed(failed);
		presenter.present(new PromotionExportGenerateResponse(failed.exportId(), Outcome.FAILED, failed, reason));
	}

	private static final class RowCounter implements Consumer<PromotionExportRow>{
		private final PromotionExportFile file;
		private long count;

		private RowCounter(PromotionExportFile file){
			this.file = file;
		}

		@Override
		public void accept(PromotionExportRow row){
			file.append(row);
			count++;
		}
	}
}

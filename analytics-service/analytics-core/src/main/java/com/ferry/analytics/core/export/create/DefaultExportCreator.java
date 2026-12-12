package com.ferry.analytics.core.export.create;

import com.ferry.analytics.domain.common.exception.ExportConflictException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDelimiter;
import com.ferry.analytics.domain.export.ExportFilter;
import com.ferry.analytics.domain.export.ExportFormat;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.token.AnalyticsAuthPrincipal;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDate;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultExportCreator implements ExportCreator{
	private final ExportCreateGateway gateway;
	private final IdGenerator idGenerator;
	private final Clock clock;

	@Override
	public Export create(AnalyticsAuthPrincipal principal, ExportKind kind, LocalDate from, LocalDate to,
	                     ExportFormat format, ExportDelimiter delimiter, ExportFilter filter){
		Export export = Export.request(idGenerator.generateId(), kind, principal.tenantId(), principal.userId(),
				principal.fullName(), from, to, format, delimiter, filter, principal.timeZone(), clock.instant());
		if(!gateway.reserve(export)){
			throw new ExportConflictException("You already have " + export.kind().withArticle() +
					" running. You will be notified when it is done.");
		}
		try{
			gateway.save(export);
			gateway.enqueue(export);
		}catch(RuntimeException e){
			gateway.release(export);
			throw e;
		}
		return export;
	}
}

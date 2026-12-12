package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.export.generate.ExportRowGateway;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportRow;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class KindExportRowGateway implements ExportRowGateway{
	private final Map<ExportKind, ExportSource> sources = new EnumMap<>(ExportKind.class);

	public KindExportRowGateway(List<ExportSource> sources){
		sources.forEach(source -> this.sources.put(source.kind(), source));
	}

	@Override
	public List<String> columns(ExportKind kind){
		return source(kind).columns();
	}

	@Override
	public void streamRows(Export export, Consumer<ExportRow> consumer){
		source(export.kind()).streamRows(export, consumer);
	}

	private ExportSource source(ExportKind kind){
		ExportSource found = sources.get(kind);
		if(found == null){
			throw new IllegalStateException("No row source is registered for the " + kind.label());
		}
		return found;
	}
}

package com.ferry.analytics.domain.export;

import com.ferry.analytics.domain.common.exception.InvalidAnalyticStateException;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportFilter(List<String> serviceIds) implements ExportFilter{
	public static final int MAX_SERVICES = 50;

	public OrderExportFilter{
		if(serviceIds == null){
			serviceIds = List.of();
		}
		if(serviceIds.stream().anyMatch(id -> id == null || id.isBlank())){
			throw new InvalidAnalyticStateException("Service ids must not be blank");
		}
		serviceIds = serviceIds.stream().map(String::strip).distinct().toList();
		if(serviceIds.size() > MAX_SERVICES){
			throw new InvalidAnalyticStateException("An order export can filter at most " + MAX_SERVICES +
					" services");
		}
	}

	public static OrderExportFilter none(){
		return new OrderExportFilter(List.of());
	}

	@Override
	public ExportKind kind(){
		return ExportKind.ORDER;
	}

	public boolean allServices(){
		return serviceIds.isEmpty();
	}
}

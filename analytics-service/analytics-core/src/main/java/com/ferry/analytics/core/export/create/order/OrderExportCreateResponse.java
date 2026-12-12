package com.ferry.analytics.core.export.create.order;

import com.ferry.analytics.domain.export.Export;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportCreateResponse(Export export, List<String> serviceIds){
}

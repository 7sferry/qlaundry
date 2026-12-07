package com.ferry.analytics.core.export.order.download;

import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportDownload;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportDownloadResponse(OrderExport export, OrderExportDownload download){
}

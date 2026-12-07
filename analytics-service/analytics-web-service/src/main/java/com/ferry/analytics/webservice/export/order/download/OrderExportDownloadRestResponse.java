package com.ferry.analytics.webservice.export.order.download;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportDownloadRestResponse(String url, long expiresAt, String fileName, long rowCount,
                                              boolean truncated){
}

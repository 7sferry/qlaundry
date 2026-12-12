package com.ferry.analytics.webservice.export.download;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportDownloadRestResponse(String url, long expiresAt, String fileName, long rowCount){
}

package com.ferry.analytics.webservice.export.order.create;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportCreateRestResponse(String exportId, String status, String from, String to, String format,
                                            String delimiter, long expiresAt){
}

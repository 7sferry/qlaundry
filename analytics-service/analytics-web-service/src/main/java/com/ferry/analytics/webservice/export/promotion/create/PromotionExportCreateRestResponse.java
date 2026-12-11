package com.ferry.analytics.webservice.export.promotion.create;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportCreateRestResponse(String exportId, String status, String from, String to,
                                                String format, String delimiter, long expiresAt){
}

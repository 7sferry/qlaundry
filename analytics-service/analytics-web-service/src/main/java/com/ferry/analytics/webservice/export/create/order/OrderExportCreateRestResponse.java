package com.ferry.analytics.webservice.export.create.order;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportCreateRestResponse(String exportId, String status, String from, String to, String format,
                                            String delimiter, List<String> serviceIds, long expiresAt){
}

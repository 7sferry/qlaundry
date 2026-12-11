package com.ferry.analytics.gateway.export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportNotificationMessage(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	String label,
	long finishedAt){
}

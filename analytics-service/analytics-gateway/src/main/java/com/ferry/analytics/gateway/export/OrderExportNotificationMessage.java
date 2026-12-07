package com.ferry.analytics.gateway.export;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportNotificationMessage(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	String label,
	long finishedAt){
}

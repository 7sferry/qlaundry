package com.ferry.notification.webservice.staffnotification.promotionexportfinished;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@JsonIgnoreProperties(ignoreUnknown = true)
public record PromotionExportNotificationMessage(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	String label,
	long finishedAt){
}

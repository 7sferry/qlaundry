package com.ferry.notification.webservice.staffnotification.exportfinished;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderExportNotificationMessage(
	String exportId,
	String tenantId,
	String staffId,
	String staffName,
	String label,
	long finishedAt){
}

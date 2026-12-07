package com.ferry.notification.core.staffnotification.exportfinished;

import com.ferry.notification.domain.staffnotification.StaffNotification;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderExportNotificationResponse(List<StaffNotification> delivered){
}

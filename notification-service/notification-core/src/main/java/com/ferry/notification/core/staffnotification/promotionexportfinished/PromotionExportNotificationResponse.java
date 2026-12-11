package com.ferry.notification.core.staffnotification.promotionexportfinished;

import com.ferry.notification.domain.staffnotification.StaffNotification;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record PromotionExportNotificationResponse(List<StaffNotification> delivered){
}

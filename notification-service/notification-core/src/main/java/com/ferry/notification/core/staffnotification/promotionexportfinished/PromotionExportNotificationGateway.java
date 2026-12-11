package com.ferry.notification.core.staffnotification.promotionexportfinished;

import com.ferry.notification.domain.staffnotification.StaffNotification;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface PromotionExportNotificationGateway{
	boolean isDelivered(String eventId, String staffId);

	StaffNotification save(StaffNotification notification);
}

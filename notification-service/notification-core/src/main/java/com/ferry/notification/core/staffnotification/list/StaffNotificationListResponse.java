package com.ferry.notification.core.staffnotification.list;

import com.ferry.notification.domain.staffnotification.StaffNotification;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffNotificationListResponse(List<StaffNotification> notifications, String nextCursor,
                                            String prevCursor){
}

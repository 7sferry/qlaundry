package com.ferry.notification.core.staffnotification.list;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationListUseCase{
	void execute(StaffNotificationListRequest request, NotificationAuthPrincipal principal,
	             StaffNotificationListPresenter presenter);
}

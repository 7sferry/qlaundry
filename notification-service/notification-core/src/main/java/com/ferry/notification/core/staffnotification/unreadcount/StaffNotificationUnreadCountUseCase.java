package com.ferry.notification.core.staffnotification.unreadcount;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationUnreadCountUseCase{
	void execute(NotificationAuthPrincipal principal, StaffNotificationUnreadCountPresenter presenter);
}

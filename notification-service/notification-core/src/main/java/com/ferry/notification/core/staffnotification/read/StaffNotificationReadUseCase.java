package com.ferry.notification.core.staffnotification.read;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationReadUseCase{
	void execute(StaffNotificationReadRequest request, NotificationAuthPrincipal principal,
	             StaffNotificationReadPresenter presenter);
}

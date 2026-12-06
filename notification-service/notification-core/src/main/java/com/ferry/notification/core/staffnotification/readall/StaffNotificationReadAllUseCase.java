package com.ferry.notification.core.staffnotification.readall;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface StaffNotificationReadAllUseCase{
	void execute(NotificationAuthPrincipal principal, StaffNotificationReadAllPresenter presenter);
}

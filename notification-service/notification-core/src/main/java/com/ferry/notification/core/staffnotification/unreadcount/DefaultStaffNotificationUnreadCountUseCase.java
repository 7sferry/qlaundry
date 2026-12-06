package com.ferry.notification.core.staffnotification.unreadcount;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffNotificationUnreadCountUseCase implements StaffNotificationUnreadCountUseCase{
	private final StaffNotificationUnreadCountGateway gateway;

	@Override
	public void execute(NotificationAuthPrincipal principal, StaffNotificationUnreadCountPresenter presenter){
		long count = gateway.countUnread(principal.tenantId(), principal.userId());
		presenter.present(new StaffNotificationUnreadCountResponse(count));
	}

}

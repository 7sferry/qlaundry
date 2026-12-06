package com.ferry.notification.core.staffnotification.readall;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffNotificationReadAllUseCase implements StaffNotificationReadAllUseCase{
	private final StaffNotificationReadAllGateway gateway;

	@Override
	public void execute(NotificationAuthPrincipal principal, StaffNotificationReadAllPresenter presenter){
		int updated = gateway.markAllRead(principal.tenantId(), principal.userId(), Instant.now());
		presenter.present(new StaffNotificationReadAllResponse(updated));
	}

}

package com.ferry.notification.core.staffnotification.read;

import com.ferry.notification.domain.exception.NotificationNotFoundException;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffNotificationReadUseCase implements StaffNotificationReadUseCase{
	private final StaffNotificationReadGateway gateway;

	@Override
	public void execute(StaffNotificationReadRequest request, NotificationAuthPrincipal principal,
	                    StaffNotificationReadPresenter presenter){
		request.validate();
		StaffNotification notification = gateway.findById(request.notificationId(), principal.tenantId(),
						principal.userId())
				.orElseThrow(() -> new NotificationNotFoundException("Notification Not Found"));
		if(notification.read()){
			presenter.present(new StaffNotificationReadResponse(notification));
			return;
		}
		StaffNotification saved = gateway.save(notification.markRead());
		presenter.present(new StaffNotificationReadResponse(saved));
	}

}

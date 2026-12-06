package com.ferry.notification.webservice.staffnotification.read;

import com.ferry.notification.core.staffnotification.read.StaffNotificationReadPresenter;
import com.ferry.notification.core.staffnotification.read.StaffNotificationReadResponse;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffNotificationReadPresenter implements StaffNotificationReadPresenter{
	private ResponseEntity<StaffNotificationReadRestResponse> responseEntity;

	@Override
	public void present(StaffNotificationReadResponse response){
		StaffNotification notification = response.notification();
		responseEntity = ResponseEntity.ok(new StaffNotificationReadRestResponse(notification.id(),
				notification.read(), notification.read() ? notification.readAt().toEpochMilli() : null));
	}

}

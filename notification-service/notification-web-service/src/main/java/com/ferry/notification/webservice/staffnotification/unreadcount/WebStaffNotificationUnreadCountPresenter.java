package com.ferry.notification.webservice.staffnotification.unreadcount;

import com.ferry.notification.core.staffnotification.unreadcount.StaffNotificationUnreadCountPresenter;
import com.ferry.notification.core.staffnotification.unreadcount.StaffNotificationUnreadCountResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffNotificationUnreadCountPresenter implements StaffNotificationUnreadCountPresenter{
	private ResponseEntity<StaffNotificationUnreadCountRestResponse> responseEntity;

	@Override
	public void present(StaffNotificationUnreadCountResponse response){
		responseEntity = ResponseEntity.ok(new StaffNotificationUnreadCountRestResponse(response.count()));
	}

}

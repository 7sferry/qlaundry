package com.ferry.notification.webservice.staffnotification.readall;

import com.ferry.notification.core.staffnotification.readall.StaffNotificationReadAllPresenter;
import com.ferry.notification.core.staffnotification.readall.StaffNotificationReadAllResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffNotificationReadAllPresenter implements StaffNotificationReadAllPresenter{
	private ResponseEntity<StaffNotificationReadAllRestResponse> responseEntity;

	@Override
	public void present(StaffNotificationReadAllResponse response){
		responseEntity = ResponseEntity.ok(new StaffNotificationReadAllRestResponse(response.updated()));
	}

}

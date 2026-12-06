package com.ferry.notification.webservice.staffnotification.list;

import com.ferry.notification.core.staffnotification.list.StaffNotificationListPresenter;
import com.ferry.notification.core.staffnotification.list.StaffNotificationListResponse;
import com.ferry.notification.webservice.staffnotification.list.StaffNotificationListRestResponse.Notification;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffNotificationListPresenter implements StaffNotificationListPresenter{
	private ResponseEntity<StaffNotificationListRestResponse> responseEntity;

	@Override
	public void present(StaffNotificationListResponse response){
		List<Notification> notifications = response.notifications().stream()
				.map(o -> new Notification(o.id(), o.type().name(), o.referenceId(), o.referenceNumber(),
						o.actorName(), o.selfAssigned(), o.read(), o.createdAt().toEpochMilli()))
				.toList();
		responseEntity = ResponseEntity.ok(new StaffNotificationListRestResponse(notifications, response.nextCursor(),
				response.prevCursor()));
	}

}

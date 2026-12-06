package com.ferry.notification.webservice.staffnotification.assigned;

import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationPresenter;
import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationResponse;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import lombok.Getter;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamStaffAssignedNotificationPresenter implements StaffAssignedNotificationPresenter{
	private List<StaffNotification> delivered = List.of();

	@Override
	public void present(StaffAssignedNotificationResponse response){
		delivered = response.delivered();
	}
}

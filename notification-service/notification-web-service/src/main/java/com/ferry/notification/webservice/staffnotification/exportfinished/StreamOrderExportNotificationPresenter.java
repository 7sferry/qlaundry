package com.ferry.notification.webservice.staffnotification.exportfinished;

import com.ferry.notification.core.staffnotification.exportfinished.OrderExportNotificationPresenter;
import com.ferry.notification.core.staffnotification.exportfinished.OrderExportNotificationResponse;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import lombok.Getter;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamOrderExportNotificationPresenter implements OrderExportNotificationPresenter{
	private List<StaffNotification> delivered = List.of();

	@Override
	public void present(OrderExportNotificationResponse response){
		delivered = response.delivered();
	}
}

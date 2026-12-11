package com.ferry.notification.webservice.staffnotification.promotionexportfinished;

import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationPresenter;
import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationResponse;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import lombok.Getter;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamPromotionExportNotificationPresenter implements PromotionExportNotificationPresenter{
	private List<StaffNotification> delivered = List.of();

	@Override
	public void present(PromotionExportNotificationResponse response){
		delivered = response.delivered();
	}
}

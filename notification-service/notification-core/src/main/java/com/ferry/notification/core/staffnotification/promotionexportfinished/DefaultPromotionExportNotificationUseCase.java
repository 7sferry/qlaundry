package com.ferry.notification.core.staffnotification.promotionexportfinished;

import com.ferry.notification.core.staffnotification.push.StaffNotificationPushGateway;
import com.ferry.notification.domain.exception.InvalidaNotificationStateException;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Set;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultPromotionExportNotificationUseCase implements PromotionExportNotificationUseCase{
	private static final Set<StaffNotificationType> EXPORT_TYPES = Set.of(StaffNotificationType.PROMOTION_EXPORT_READY,
			StaffNotificationType.PROMOTION_EXPORT_FAILED);

	private final PromotionExportNotificationGateway gateway;
	private final StaffNotificationPushGateway pushGateway;

	@Override
	public void execute(PromotionExportNotificationRequest request, PromotionExportNotificationPresenter presenter){
		request.validate();
		if(!EXPORT_TYPES.contains(request.type())){
			throw new InvalidaNotificationStateException(request.type() + " is not a promotion export notification");
		}
		if(gateway.isDelivered(request.eventId(), request.staffId())){
			presenter.present(new PromotionExportNotificationResponse(List.of()));
			return;
		}
		StaffNotification saved = gateway.save(StaffNotification.deliver(request.eventId(), request.tenantId(),
				request.staffId(), request.type(), request.exportId(), request.label(), request.staffId(),
				request.staffName()));
		pushGateway.push(List.of(saved));
		presenter.present(new PromotionExportNotificationResponse(List.of(saved)));
	}
}

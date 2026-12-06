package com.ferry.notification.core.staffnotification.assigned;

import com.ferry.notification.core.staffnotification.push.StaffNotificationPushGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffAssignedNotificationUseCase implements StaffAssignedNotificationUseCase{
	private final StaffAssignedNotificationGateway gateway;
	private final StaffNotificationPushGateway pushGateway;

	@Override
	public void execute(StaffAssignedNotificationRequest request, StaffAssignedNotificationPresenter presenter){
		request.validate();
		Set<String> delivered = gateway.findDeliveredStaffIds(request.eventId());
		List<StaffNotification> pending = request.staffIds().stream()
				.filter(staffId -> staffId != null && !staffId.isBlank())
				.map(String::trim)
				.collect(Collectors.toCollection(LinkedHashSet::new))
				.stream()
				.filter(staffId -> !delivered.contains(staffId))
				.map(staffId -> StaffNotification.deliver(request.eventId(), request.tenantId(), staffId,
						StaffNotificationType.ORDER_STAFF_ASSIGNED, request.orderId(), request.orderNumber(),
						request.assignedBy(), request.assignedByName()))
				.toList();
		if(pending.isEmpty()){
			presenter.present(new StaffAssignedNotificationResponse(List.of()));
			return;
		}
		List<StaffNotification> saved = gateway.saveAll(pending);
		pushGateway.push(saved);
		presenter.present(new StaffAssignedNotificationResponse(saved));
	}

}

package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.promotionexportfinished.PromotionExportNotificationGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.gateway.staffnotification.entity.StaffNotificationJpa;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaPromotionExportNotificationGateway implements PromotionExportNotificationGateway{
	private final StaffNotificationJpaRepository staffNotificationJpaRepository;
	private final IdGenerator idGenerator;

	@Override
	public boolean isDelivered(String eventId, String staffId){
		return staffNotificationJpaRepository.findStaffIdsByEventId(eventId).contains(staffId);
	}

	@Override
	public StaffNotification save(StaffNotification notification){
		return StaffNotificationJpa.construct(staffNotificationJpaRepository.saveAndFlush(
				StaffNotificationJpa.construct(idGenerator.generateId(), notification)));
	}
}

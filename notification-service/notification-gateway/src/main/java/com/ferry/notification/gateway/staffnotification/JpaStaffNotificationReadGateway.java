package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.read.StaffNotificationReadGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.gateway.staffnotification.entity.StaffNotificationJpa;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffNotificationReadGateway implements StaffNotificationReadGateway{
	private final StaffNotificationJpaRepository staffNotificationJpaRepository;

	@Override
	public Optional<StaffNotification> findById(String notificationId, String tenantId, String staffId){
		return staffNotificationJpaRepository.findByIdAndTenantIdAndStaffIdAndDeletedIsFalse(notificationId, tenantId,
						staffId)
				.map(StaffNotificationJpa::construct);
	}

	@Override
	public StaffNotification save(StaffNotification notification){
		StaffNotificationJpa saved = staffNotificationJpaRepository.saveAndFlush(
				StaffNotificationJpa.construct(notification.id(), notification));
		return StaffNotificationJpa.construct(saved);
	}

}

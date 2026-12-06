package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.readall.StaffNotificationReadAllGateway;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffNotificationReadAllGateway implements StaffNotificationReadAllGateway{
	private final StaffNotificationJpaRepository staffNotificationJpaRepository;

	@Override
	public int markAllRead(String tenantId, String staffId, Instant readAt){
		return staffNotificationJpaRepository.markAllRead(tenantId, staffId, readAt);
	}

}

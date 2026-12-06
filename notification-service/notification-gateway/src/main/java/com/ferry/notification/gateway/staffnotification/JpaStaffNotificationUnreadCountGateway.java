package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.unreadcount.StaffNotificationUnreadCountGateway;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffNotificationUnreadCountGateway implements StaffNotificationUnreadCountGateway{
	private final StaffNotificationJpaRepository staffNotificationJpaRepository;

	@Override
	public long countUnread(String tenantId, String staffId){
		return staffNotificationJpaRepository.countUnread(tenantId, staffId);
	}

}

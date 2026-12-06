package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.assigned.StaffAssignedNotificationGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.gateway.staffnotification.entity.StaffNotificationJpa;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import com.ferry.utils.generator.IdGenerator;
import lombok.RequiredArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffAssignedNotificationGateway implements StaffAssignedNotificationGateway{
	private final StaffNotificationJpaRepository staffNotificationJpaRepository;
	private final IdGenerator idGenerator;

	@Override
	public Set<String> findDeliveredStaffIds(String eventId){
		return new HashSet<>(staffNotificationJpaRepository.findStaffIdsByEventId(eventId));
	}

	@Override
	public List<StaffNotification> saveAll(List<StaffNotification> notifications){
		List<StaffNotificationJpa> entities = notifications.stream()
				.map(notification -> StaffNotificationJpa.construct(idGenerator.generateId(), notification))
				.toList();
		return staffNotificationJpaRepository.saveAllAndFlush(entities).stream()
				.map(StaffNotificationJpa::construct)
				.toList();
	}

}

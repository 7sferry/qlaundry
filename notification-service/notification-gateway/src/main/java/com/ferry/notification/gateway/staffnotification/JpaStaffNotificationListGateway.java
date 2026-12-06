package com.ferry.notification.gateway.staffnotification;

import com.ferry.notification.core.staffnotification.list.StaffNotificationListGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationFilter;
import com.ferry.notification.gateway.staffnotification.entity.StaffNotificationJpa;
import com.ferry.notification.gateway.staffnotification.repository.StaffNotificationJpaRepository;
import com.ferry.utils.pagination.CursorFetch;
import com.ferry.utils.pagination.PageDirection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class JpaStaffNotificationListGateway implements StaffNotificationListGateway{
	private final StaffNotificationJpaRepository staffNotificationJpaRepository;

	@Override
	public CursorFetch<StaffNotification> findByFilter(StaffNotificationFilter filter){
		Pageable pageable = PageRequest.ofSize(filter.pageSize() + 1);
		List<StaffNotificationJpa> rows;
		if(filter.cursorId() == null){
			rows = staffNotificationJpaRepository.findNewest(filter.tenantId(), filter.staffId(), pageable);
		}else if(filter.pageDirection() == PageDirection.PREV){
			rows = staffNotificationJpaRepository.findNewerThan(filter.tenantId(), filter.staffId(), filter.cursorId(),
					pageable);
		}else{
			rows = staffNotificationJpaRepository.findOlderThan(filter.tenantId(), filter.staffId(), filter.cursorId(),
					pageable);
		}
		List<StaffNotification> notifications = rows.stream()
				.map(StaffNotificationJpa::construct)
				.toList();
		return CursorFetch.of(notifications, filter.pageSize(), filter.pageDirection());
	}

}

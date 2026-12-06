package com.ferry.notification.domain.staffnotification;

import com.ferry.utils.pagination.PageCursor;
import com.ferry.utils.pagination.PageDirection;
import lombok.Builder;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record StaffNotificationFilter(
	String tenantId,
	String staffId,
	PageDirection pageDirection,
	PageCursor cursor,
	int pageSize){

	public String cursorId(){
		return cursor == null ? null : cursor.id();
	}

}

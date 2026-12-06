package com.ferry.notification.core.staffnotification.list;

import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationFilter;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import com.ferry.utils.pagination.CursorFetch;
import com.ferry.utils.pagination.CursorPage;
import com.ferry.utils.pagination.CursorPaginator;
import com.ferry.utils.pagination.PageCursor;
import com.ferry.utils.pagination.PageDirection;
import com.ferry.utils.pagination.PaginationConstant;
import lombok.RequiredArgsConstructor;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultStaffNotificationListUseCase implements StaffNotificationListUseCase{
	private final StaffNotificationListGateway gateway;

	@Override
	public void execute(StaffNotificationListRequest request, NotificationAuthPrincipal principal,
	                    StaffNotificationListPresenter presenter){
		request.validate();
		PageDirection direction = PageDirection.direction(request.before());
		PageCursor cursor = PageCursor.cursor(request.after(), request.before());
		int pageSize = PaginationConstant.resolvePageSize(request.pageSize());
		StaffNotificationFilter filter = StaffNotificationFilter.builder()
				.tenantId(principal.tenantId())
				.staffId(principal.userId())
				.pageDirection(direction)
				.cursor(cursor)
				.pageSize(pageSize)
				.build();
		CursorFetch<StaffNotification> fetch = gateway.findByFilter(filter);
		CursorPage<StaffNotification> page = CursorPaginator.paginate(fetch, direction, cursor != null,
				row -> List.of(row.id(), row.id()));
		presenter.present(new StaffNotificationListResponse(page.items(), page.nextCursor(), page.prevCursor()));
	}

}

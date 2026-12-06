package com.ferry.notification.core.staffnotification.list;

import com.ferry.notification.domain.staff.StaffRole;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationFilter;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import com.ferry.utils.pagination.CursorCodec;
import com.ferry.utils.pagination.CursorFetch;
import com.ferry.utils.pagination.PageDirection;
import com.ferry.utils.pagination.PaginationConstant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultStaffNotificationListUseCaseTest{

	private static final String TENANT_ID = "01TENANTSEGARWANGI000000";
	private static final String RINA_ID = "01STAFFRINAMARLINA000000";
	private static final String HENDRA_ID = "01STAFFHENDRAWIJAYA00000";
	private static final String NEWER_ID = "01NOTIFKARPETMERAH000000";
	private static final String OLDER_ID = "01NOTIFHANDUKPUTIH000000";

	@Mock
	private StaffNotificationListGateway gateway;
	@Mock
	private StaffNotificationListPresenter presenter;
	@Captor
	private ArgumentCaptor<StaffNotificationFilter> filterCaptor;
	@Captor
	private ArgumentCaptor<StaffNotificationListResponse> responseCaptor;
	@InjectMocks
	private DefaultStaffNotificationListUseCase useCase;

	@Test
	void givenNoCursor_whenListing_thenAsksForTheCallersNewestPage(){
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(RINA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(new CursorFetch<StaffNotification>(List.of(), false)).given(gateway)
				.findByFilter(any(StaffNotificationFilter.class));

		useCase.execute(new StaffNotificationListRequest(null, null, null), principal, presenter);

		then(gateway).should().findByFilter(filterCaptor.capture());
		thenSoftly(softly -> {
			softly.then(filterCaptor.getValue().tenantId()).isEqualTo(TENANT_ID);
			softly.then(filterCaptor.getValue().staffId()).isEqualTo(RINA_ID);
			softly.then(filterCaptor.getValue().cursor()).isNull();
			softly.then(filterCaptor.getValue().pageDirection()).isEqualTo(PageDirection.NEXT);
			softly.then(filterCaptor.getValue().pageSize()).isEqualTo(PaginationConstant.DEFAULT_PAGE_SIZE);
		});
	}

	@Test
	void givenMoreRows_whenListing_thenReturnsANextCursorAtTheOldestRow(){
		Instant now = Instant.now();
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(RINA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		StaffNotification newer = new StaffNotification(NEWER_ID, "01NOTIFEVENTKARPET000000", TENANT_ID, RINA_ID,
				StaffNotificationType.ORDER_STAFF_ASSIGNED, "01ORDERKARPET00000000000", "INV-20261206-8RS9TU",
				HENDRA_ID, "Hendra Wijaya", null, 0, now, now);
		StaffNotification older = new StaffNotification(OLDER_ID, "01NOTIFEVENTHANDUK000000", TENANT_ID, RINA_ID,
				StaffNotificationType.ORDER_STAFF_ASSIGNED, "01ORDERHANDUK00000000000", "INV-20261205-2VW3XY",
				RINA_ID, "Rina Marlina", now, 1, now.minusSeconds(3600), now);
		willReturn(new CursorFetch<>(List.of(newer, older), true)).given(gateway)
				.findByFilter(any(StaffNotificationFilter.class));

		useCase.execute(new StaffNotificationListRequest(null, null, 2), principal, presenter);

		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().notifications()).containsExactly(newer, older);
			softly.then(responseCaptor.getValue().nextCursor()).isEqualTo(CursorCodec.encode(OLDER_ID, OLDER_ID));
			softly.then(responseCaptor.getValue().prevCursor()).isNull();
		});
	}

	@Test
	void givenABeforeCursor_whenListing_thenPagesBackwards(){
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(RINA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		String before = CursorCodec.encode(OLDER_ID, OLDER_ID);
		willReturn(new CursorFetch<StaffNotification>(List.of(), false)).given(gateway)
				.findByFilter(any(StaffNotificationFilter.class));

		useCase.execute(new StaffNotificationListRequest(null, before, 10), principal, presenter);

		then(gateway).should().findByFilter(filterCaptor.capture());
		thenSoftly(softly -> {
			softly.then(filterCaptor.getValue().pageDirection()).isEqualTo(PageDirection.PREV);
			softly.then(filterCaptor.getValue().cursorId()).isEqualTo(OLDER_ID);
			softly.then(filterCaptor.getValue().pageSize()).isEqualTo(10);
		});
	}

}

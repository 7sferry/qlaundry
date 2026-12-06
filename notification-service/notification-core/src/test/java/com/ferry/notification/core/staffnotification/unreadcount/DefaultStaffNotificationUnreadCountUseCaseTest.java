package com.ferry.notification.core.staffnotification.unreadcount;

import com.ferry.notification.domain.staff.StaffRole;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultStaffNotificationUnreadCountUseCaseTest{

	private static final String TENANT_ID = "01TENANTCUCIKILAT0000000";
	private static final String FAJAR_ID = "01STAFFFAJARNUGROHO00000";

	@Mock
	private StaffNotificationUnreadCountGateway gateway;
	@Mock
	private StaffNotificationUnreadCountPresenter presenter;
	@Captor
	private ArgumentCaptor<StaffNotificationUnreadCountResponse> responseCaptor;
	@InjectMocks
	private DefaultStaffNotificationUnreadCountUseCase useCase;

	@Test
	void givenUnreadNotifications_whenCounting_thenPresentsTheCallersCount(){
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(FAJAR_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(7L).given(gateway).countUnread(anyString(), anyString());

		useCase.execute(principal, presenter);

		then(gateway).should().countUnread(TENANT_ID, FAJAR_ID);
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().count()).isEqualTo(7L);
		});
	}

}

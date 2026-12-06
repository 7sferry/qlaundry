package com.ferry.notification.core.staffnotification.readall;

import com.ferry.notification.domain.staff.StaffRole;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultStaffNotificationReadAllUseCaseTest{

	private static final String TENANT_ID = "01TENANTLAUNDRYPUTRI0000";
	private static final String WAHYU_ID = "01STAFFWAHYUHIDAYAT00000";

	@Mock
	private StaffNotificationReadAllGateway gateway;
	@Mock
	private StaffNotificationReadAllPresenter presenter;
	@Captor
	private ArgumentCaptor<StaffNotificationReadAllResponse> responseCaptor;
	@InjectMocks
	private DefaultStaffNotificationReadAllUseCase useCase;

	@Test
	void givenUnreadNotifications_whenReadingAll_thenMarksTheCallersOnesRead(){
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(WAHYU_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(4).given(gateway).markAllRead(anyString(), anyString(), any(Instant.class));

		useCase.execute(principal, presenter);

		then(gateway).should().markAllRead(eq(TENANT_ID), eq(WAHYU_ID), any(Instant.class));
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().updated()).isEqualTo(4);
		});
	}

}

package com.ferry.notification.core.staffnotification.read;

import com.ferry.notification.domain.exception.NotificationNotFoundException;
import com.ferry.notification.domain.staff.StaffRole;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.never;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultStaffNotificationReadUseCaseTest{

	private static final String TENANT_ID = "01TENANTHARUMSARI0000000";
	private static final String LINDA_ID = "01STAFFLINDAPERMATA00000";
	private static final String AGUS_ID = "01STAFFAGUSSALIM00000000";
	private static final String NOTIFICATION_ID = "01NOTIFJASHITAM000000000";

	@Mock
	private StaffNotificationReadGateway gateway;
	@Mock
	private StaffNotificationReadPresenter presenter;
	@Captor
	private ArgumentCaptor<StaffNotification> notificationCaptor;
	@Captor
	private ArgumentCaptor<StaffNotificationReadResponse> responseCaptor;
	@InjectMocks
	private DefaultStaffNotificationReadUseCase useCase;

	@Test
	void givenABlankNotificationId_whenReading_thenRejectsTheRequest(){
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(LINDA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> {
			softly.thenThrownBy(() -> useCase.execute(new StaffNotificationReadRequest(""), principal, presenter))
					.isInstanceOf(ConstraintViolationException.class);
		});
		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnotherStaffsNotification_whenReading_thenNotFound(){
		;
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(LINDA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(Optional.empty()).given(gateway).findById(anyString(), anyString(), anyString());

		thenSoftly(softly -> {
			softly.thenThrownBy(() -> useCase.execute(new StaffNotificationReadRequest(NOTIFICATION_ID), principal,
							presenter))
					.isInstanceOf(NotificationNotFoundException.class)
					.hasMessage("Notification Not Found");
		});
		then(gateway).should().findById(NOTIFICATION_ID, TENANT_ID, LINDA_ID);
		then(gateway).should(never()).save(any(StaffNotification.class));
	}

	@Test
	void givenAnUnreadNotification_whenReading_thenMarksItRead(){
		Instant now = Instant.now();
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(LINDA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		StaffNotification unread = new StaffNotification(NOTIFICATION_ID, "01NOTIFEVENTJAS000000000", TENANT_ID,
				LINDA_ID, StaffNotificationType.ORDER_STAFF_ASSIGNED, "01ORDERJASHITAM000000000",
				"INV-20261206-6AB7CD", AGUS_ID, "Agus Salim", null, 0, now, now);
		willReturn(Optional.of(unread)).given(gateway).findById(anyString(), anyString(), anyString());
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).save(any(StaffNotification.class));

		useCase.execute(new StaffNotificationReadRequest(NOTIFICATION_ID), principal, presenter);

		then(gateway).should().save(notificationCaptor.capture());
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(notificationCaptor.getValue().id()).isEqualTo(NOTIFICATION_ID);
			softly.then(notificationCaptor.getValue().read()).isTrue();
			softly.then(responseCaptor.getValue().notification()).isEqualTo(notificationCaptor.getValue());
		});
	}

	@Test
	void givenAnAlreadyReadNotification_whenReading_thenSavesNothing(){
		Instant now = Instant.now();
		NotificationAuthPrincipal principal = NotificationAuthPrincipal.builder()
				.userId(LINDA_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		StaffNotification read = new StaffNotification(NOTIFICATION_ID, "01NOTIFEVENTJAS000000000", TENANT_ID,
				LINDA_ID, StaffNotificationType.ORDER_STAFF_ASSIGNED, "01ORDERJASHITAM000000000",
				"INV-20261206-6AB7CD", LINDA_ID, "Linda Permata", now, 1, now, now);
		willReturn(Optional.of(read)).given(gateway).findById(anyString(), anyString(), anyString());

		useCase.execute(new StaffNotificationReadRequest(NOTIFICATION_ID), principal, presenter);

		then(gateway).should(never()).save(any(StaffNotification.class));
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().notification()).isEqualTo(read);
		});
	}

}

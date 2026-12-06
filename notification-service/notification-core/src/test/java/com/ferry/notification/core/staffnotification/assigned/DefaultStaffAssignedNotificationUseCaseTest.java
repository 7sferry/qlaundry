package com.ferry.notification.core.staffnotification.assigned;

import com.ferry.notification.core.staffnotification.push.StaffNotificationPushGateway;
import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
class DefaultStaffAssignedNotificationUseCaseTest{

	private static final String EVENT_ID = "01NOTIFEVENTGORDEN000000";
	private static final String TENANT_ID = "01TENANTBERSIHKILAT00000";
	private static final String ORDER_ID = "01ORDERGORDENHIJAU000000";
	private static final String ORDER_NUMBER = "INV-20261206-5MN7PQ";
	private static final String DEWI_ID = "01STAFFDEWILESTARI000000";
	private static final String BAGUS_ID = "01STAFFBAGUSSETIAWAN0000";
	private static final String YANTI_ID = "01STAFFYANTIKUSUMA000000";

	@Mock
	private StaffAssignedNotificationGateway gateway;
	@Mock
	private StaffNotificationPushGateway pushGateway;
	@Mock
	private StaffAssignedNotificationPresenter presenter;
	@Captor
	private ArgumentCaptor<List<StaffNotification>> notificationsCaptor;
	@Captor
	private ArgumentCaptor<StaffAssignedNotificationResponse> responseCaptor;
	@InjectMocks
	private DefaultStaffAssignedNotificationUseCase useCase;

	@Test
	void givenABlankEventId_whenDelivering_thenRejectsTheRequest(){
		StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(" ", TENANT_ID, ORDER_ID,
				ORDER_NUMBER, List.of(BAGUS_ID), DEWI_ID, "Dewi Lestari");

		thenSoftly(softly -> {
			softly.thenThrownBy(() -> useCase.execute(request, presenter))
					.isInstanceOf(ConstraintViolationException.class);
		});
		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenNewStaff_whenDelivering_thenSavesOneNotificationEachAndPushesThem(){
		StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(EVENT_ID, TENANT_ID, ORDER_ID,
				ORDER_NUMBER, List.of(DEWI_ID, BAGUS_ID), DEWI_ID, "Dewi Lestari");
		willReturn(Set.of()).given(gateway).findDeliveredStaffIds(anyString());
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).saveAll(anyList());

		useCase.execute(request, presenter);

		then(gateway).should().saveAll(notificationsCaptor.capture());
		then(pushGateway).should().push(notificationsCaptor.getValue());
		then(presenter).should().present(responseCaptor.capture());
		List<StaffNotification> saved = notificationsCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(saved).extracting(StaffNotification::staffId).containsExactly(DEWI_ID, BAGUS_ID);
			softly.then(saved).extracting(StaffNotification::eventId).containsOnly(EVENT_ID);
			softly.then(saved).extracting(StaffNotification::tenantId).containsOnly(TENANT_ID);
			softly.then(saved).extracting(StaffNotification::type).containsOnly(StaffNotificationType.ORDER_STAFF_ASSIGNED);
			softly.then(saved).extracting(StaffNotification::referenceNumber).containsOnly(ORDER_NUMBER);
			softly.then(saved).extracting(StaffNotification::selfAssigned).containsExactly(true, false);
			softly.then(saved).extracting(StaffNotification::read).containsOnly(false);
			softly.then(responseCaptor.getValue().delivered()).isEqualTo(saved);
		});
	}

	@Test
	void givenRepeatedAndBlankStaffIds_whenDelivering_thenNotifiesEachStaffOnce(){
		StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(EVENT_ID, TENANT_ID, ORDER_ID,
				ORDER_NUMBER, List.of(YANTI_ID, ' ' + YANTI_ID, " ", BAGUS_ID), DEWI_ID, "Dewi Lestari");
		willReturn(Set.of()).given(gateway).findDeliveredStaffIds(anyString());
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).saveAll(anyList());

		useCase.execute(request, presenter);

		then(gateway).should().saveAll(notificationsCaptor.capture());
		thenSoftly(softly -> {
			softly.then(notificationsCaptor.getValue()).extracting(StaffNotification::staffId)
					.containsExactly(YANTI_ID, BAGUS_ID);
		});
	}

	@Test
	void givenARedeliveredEvent_whenDelivering_thenSkipsStaffAlreadyNotified(){
		StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(EVENT_ID, TENANT_ID, ORDER_ID,
				ORDER_NUMBER, List.of(BAGUS_ID, YANTI_ID), DEWI_ID, "Dewi Lestari");
		willReturn(Set.of(BAGUS_ID)).given(gateway).findDeliveredStaffIds(anyString());
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).saveAll(anyList());

		useCase.execute(request, presenter);

		then(gateway).should().findDeliveredStaffIds(EVENT_ID);
		then(gateway).should().saveAll(notificationsCaptor.capture());
		thenSoftly(softly -> {
			softly.then(notificationsCaptor.getValue()).extracting(StaffNotification::staffId).containsExactly(YANTI_ID);
		});
	}

	@Test
	void givenEveryStaffAlreadyNotified_whenDelivering_thenSavesAndPushesNothing(){
		StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(EVENT_ID, TENANT_ID, ORDER_ID,
				ORDER_NUMBER, List.of(BAGUS_ID), DEWI_ID, "Dewi Lestari");
		willReturn(Set.of(BAGUS_ID)).given(gateway).findDeliveredStaffIds(anyString());

		useCase.execute(request, presenter);

		then(gateway).should(never()).saveAll(anyList());
		then(pushGateway).shouldHaveNoInteractions();
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(responseCaptor.getValue().delivered()).isEmpty();
		});
	}

	@Test
	void givenNoActorName_whenDelivering_thenStillDelivers(){
		StaffAssignedNotificationRequest request = new StaffAssignedNotificationRequest(EVENT_ID, TENANT_ID, ORDER_ID,
				ORDER_NUMBER, List.of(BAGUS_ID), DEWI_ID, null);
		willReturn(Set.of()).given(gateway).findDeliveredStaffIds(anyString());
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).saveAll(anyList());

		useCase.execute(request, presenter);

		then(pushGateway).should().push(notificationsCaptor.capture());
		then(presenter).should().present(any(StaffAssignedNotificationResponse.class));
		thenSoftly(softly -> {
			softly.then(notificationsCaptor.getValue()).extracting(StaffNotification::actorName).containsOnlyNulls();
		});
	}

}

package com.ferry.notification.core.staffnotification.exportfinished;

import com.ferry.notification.core.staffnotification.push.StaffNotificationPushGateway;
import com.ferry.notification.domain.exception.InvalidaNotificationStateException;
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

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultOrderExportNotificationUseCaseTest{

	private static final String EXPORT_ID = "01EXPORTRINJANILAUNDRY000";
	private static final String TENANT_ID = "01TENANTRINJANILAUNDRY000";
	private static final String STAFF_ID = "01STAFFPUTRIMAHARANI00000";
	private static final String LABEL = "2026-11-01 to 2026-11-30";

	@Mock
	private OrderExportNotificationGateway gateway;
	@Mock
	private StaffNotificationPushGateway pushGateway;
	@Mock
	private OrderExportNotificationPresenter presenter;
	@Captor
	private ArgumentCaptor<StaffNotification> notificationCaptor;
	@Captor
	private ArgumentCaptor<OrderExportNotificationResponse> responseCaptor;
	@InjectMocks
	private DefaultOrderExportNotificationUseCase useCase;

	@Test
	void givenABlankExportId_whenDelivering_thenRejectsTheRequest(){
		OrderExportNotificationRequest request = new OrderExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.ORDER_EXPORT_READY, "", LABEL, STAFF_ID, "Putri Maharani");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnOrderAssignmentType_whenDelivering_thenRejectsIt(){
		OrderExportNotificationRequest request = new OrderExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.ORDER_STAFF_ASSIGNED, EXPORT_ID, LABEL, STAFF_ID, "Putri Maharani");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(InvalidaNotificationStateException.class)
				.hasMessage("ORDER_STAFF_ASSIGNED is not an order export notification"));

		then(gateway).shouldHaveNoInteractions();
		then(pushGateway).shouldHaveNoInteractions();
	}

	@Test
	void givenTheEventWasAlreadyDelivered_whenDelivering_thenSavesAndPushesNothing(){
		OrderExportNotificationRequest request = new OrderExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.ORDER_EXPORT_READY, EXPORT_ID, LABEL, STAFF_ID, "Putri Maharani");
		willReturn(true).given(gateway).isDelivered(EXPORT_ID, STAFF_ID);

		useCase.execute(request, presenter);

		then(gateway).should().isDelivered(EXPORT_ID, STAFF_ID);
		then(gateway).shouldHaveNoMoreInteractions();
		then(pushGateway).shouldHaveNoInteractions();
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> softly.then(responseCaptor.getValue().delivered()).isEmpty());
	}

	@Test
	void givenAReadyExport_whenDelivering_thenSavesOneNotificationForTheRequesterAndPushesIt(){
		OrderExportNotificationRequest request = new OrderExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.ORDER_EXPORT_READY, EXPORT_ID, LABEL, STAFF_ID, "Putri Maharani");
		willReturn(false).given(gateway).isDelivered(EXPORT_ID, STAFF_ID);
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).save(any(StaffNotification.class));

		useCase.execute(request, presenter);

		then(gateway).should().save(notificationCaptor.capture());
		StaffNotification saved = notificationCaptor.getValue();
		then(pushGateway).should().push(List.of(saved));
		then(presenter).should().present(responseCaptor.capture());
		thenSoftly(softly -> {
			softly.then(saved.eventId()).isEqualTo(EXPORT_ID);
			softly.then(saved.tenantId()).isEqualTo(TENANT_ID);
			softly.then(saved.staffId()).isEqualTo(STAFF_ID);
			softly.then(saved.type()).isEqualTo(StaffNotificationType.ORDER_EXPORT_READY);
			softly.then(saved.referenceId()).isEqualTo(EXPORT_ID);
			softly.then(saved.referenceNumber()).isEqualTo(LABEL);
			softly.then(saved.actorId()).isEqualTo(STAFF_ID);
			softly.then(saved.actorName()).isEqualTo("Putri Maharani");
			softly.then(saved.read()).isFalse();
			softly.then(responseCaptor.getValue().delivered()).containsExactly(saved);
		});
	}

	@Test
	void givenAFailedExport_whenDelivering_thenSavesAFailedNotification(){
		OrderExportNotificationRequest request = new OrderExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.ORDER_EXPORT_FAILED, EXPORT_ID, LABEL, STAFF_ID, null);
		willReturn(false).given(gateway).isDelivered(EXPORT_ID, STAFF_ID);
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).save(any(StaffNotification.class));

		useCase.execute(request, presenter);

		then(gateway).should().save(notificationCaptor.capture());
		thenSoftly(softly -> {
			softly.then(notificationCaptor.getValue().type()).isEqualTo(StaffNotificationType.ORDER_EXPORT_FAILED);
			softly.then(notificationCaptor.getValue().actorName()).isNull();
		});
	}
}

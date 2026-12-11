package com.ferry.notification.core.staffnotification.promotionexportfinished;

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
class DefaultPromotionExportNotificationUseCaseTest{

	private static final String EXPORT_ID = "01PROMOEXPORTSEMERULAUND0";
	private static final String TENANT_ID = "01TENANTSEMERULAUNDRY0000";
	private static final String STAFF_ID = "01STAFFAGUSSETIAWAN000000";
	private static final String LABEL = "2026-10-01 to 2026-12-31";

	@Mock
	private PromotionExportNotificationGateway gateway;
	@Mock
	private StaffNotificationPushGateway pushGateway;
	@Mock
	private PromotionExportNotificationPresenter presenter;
	@Captor
	private ArgumentCaptor<StaffNotification> notificationCaptor;
	@Captor
	private ArgumentCaptor<PromotionExportNotificationResponse> responseCaptor;
	@InjectMocks
	private DefaultPromotionExportNotificationUseCase useCase;

	@Test
	void givenABlankLabel_whenDelivering_thenRejectsTheRequest(){
		PromotionExportNotificationRequest request = new PromotionExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.PROMOTION_EXPORT_READY, EXPORT_ID, " ", STAFF_ID, "Agus Setiawan");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenAnOrderExportType_whenDelivering_thenRejectsIt(){
		PromotionExportNotificationRequest request = new PromotionExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.ORDER_EXPORT_READY, EXPORT_ID, LABEL, STAFF_ID, "Agus Setiawan");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(InvalidaNotificationStateException.class)
				.hasMessage("ORDER_EXPORT_READY is not a promotion export notification"));

		then(gateway).shouldHaveNoInteractions();
		then(pushGateway).shouldHaveNoInteractions();
	}

	@Test
	void givenTheEventWasAlreadyDelivered_whenDelivering_thenSavesAndPushesNothing(){
		PromotionExportNotificationRequest request = new PromotionExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.PROMOTION_EXPORT_READY, EXPORT_ID, LABEL, STAFF_ID, "Agus Setiawan");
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
		PromotionExportNotificationRequest request = new PromotionExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.PROMOTION_EXPORT_READY, EXPORT_ID, LABEL, STAFF_ID, "Agus Setiawan");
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
			softly.then(saved.type()).isEqualTo(StaffNotificationType.PROMOTION_EXPORT_READY);
			softly.then(saved.referenceId()).isEqualTo(EXPORT_ID);
			softly.then(saved.referenceNumber()).isEqualTo(LABEL);
			softly.then(saved.actorId()).isEqualTo(STAFF_ID);
			softly.then(saved.actorName()).isEqualTo("Agus Setiawan");
			softly.then(saved.read()).isFalse();
			softly.then(responseCaptor.getValue().delivered()).containsExactly(saved);
		});
	}

	@Test
	void givenAFailedExport_whenDelivering_thenSavesAFailedNotification(){
		PromotionExportNotificationRequest request = new PromotionExportNotificationRequest(EXPORT_ID, TENANT_ID,
				StaffNotificationType.PROMOTION_EXPORT_FAILED, EXPORT_ID, LABEL, STAFF_ID, null);
		willReturn(false).given(gateway).isDelivered(EXPORT_ID, STAFF_ID);
		willAnswer(invocation -> invocation.getArgument(0)).given(gateway).save(any(StaffNotification.class));

		useCase.execute(request, presenter);

		then(gateway).should().save(notificationCaptor.capture());
		thenSoftly(softly -> {
			softly.then(notificationCaptor.getValue().type()).isEqualTo(StaffNotificationType.PROMOTION_EXPORT_FAILED);
			softly.then(notificationCaptor.getValue().actorName()).isNull();
		});
	}
}

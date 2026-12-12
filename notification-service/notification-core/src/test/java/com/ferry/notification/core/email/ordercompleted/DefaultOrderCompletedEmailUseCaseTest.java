package com.ferry.notification.core.email.ordercompleted;

import com.ferry.notification.core.email.history.EmailHistoryGateway;
import com.ferry.notification.core.email.send.EmailSendGateway;
import com.ferry.notification.domain.Content;
import com.ferry.notification.domain.Email;
import com.ferry.notification.domain.EmailNotification;
import com.ferry.notification.domain.EmailType;
import com.ferry.notification.domain.Subject;
import com.ferry.notification.domain.exception.InvalidaNotificationStateException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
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
class DefaultOrderCompletedEmailUseCaseTest{

	private static final String TRIGGER_ID = "01TRIGGERORDERDONE0000004";
	private static final String RECIPIENT = "hendra.wijaya@posku.id";
	private static final String ORDER_NUMBER = "INV-20261211-9TU2VW";
	private static final String TENANT_NAME = "Laundry Anggrek";
	private static final String CUSTOMER_NAME = "hendra wijaya";
	private static final String SERVICE_NAME = "Cuci Setrika Kiloan";
	private static final BigDecimal TOTAL_PRICE = new BigDecimal("45000.00");
	private static final Instant COMPLETED_AT = Instant.parse("2026-12-11T09:40:00Z");
	private static final ZoneId TIME_ZONE = ZoneId.of("Asia/Jayapura");

	@Mock
	OrderCompletedEmailComposer composer;
	@Mock
	EmailSendGateway emailSendGateway;
	@Mock
	EmailHistoryGateway emailHistoryGateway;
	@InjectMocks
	DefaultOrderCompletedEmailUseCase useCase;
	@Mock
	OrderCompletedEmailPresenter presenter;
	@Captor
	ArgumentCaptor<EmailNotification> notificationCaptor;
	@Captor
	ArgumentCaptor<Content> contentCaptor;

	@Test
	void givenBlankOrderNumber_whenSending_thenThrowsConstraintViolationException(){
		OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(TRIGGER_ID, RECIPIENT, " ", TENANT_NAME,
				CUSTOMER_NAME, SERVICE_NAME, TOTAL_PRICE, COMPLETED_AT, TIME_ZONE);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(composer).shouldHaveNoInteractions();
		then(emailSendGateway).shouldHaveNoInteractions();
		then(emailHistoryGateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenMissingTimeZone_whenSending_thenThrowsConstraintViolationException(){
		OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(TRIGGER_ID, RECIPIENT, ORDER_NUMBER,
				TENANT_NAME, CUSTOMER_NAME, SERVICE_NAME, TOTAL_PRICE, COMPLETED_AT, null);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(emailSendGateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenInvalidRecipient_whenSending_thenThrowsInvalidaNotificationStateException(){
		OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(TRIGGER_ID, "hendra-no-at-sign",
				ORDER_NUMBER, TENANT_NAME, CUSTOMER_NAME, SERVICE_NAME, TOTAL_PRICE, COMPLETED_AT, TIME_ZONE);
		willReturn(Optional.empty()).given(emailHistoryGateway).findByReferenceId(TRIGGER_ID);
		willReturn("<html>done</html>").given(composer).compose(request);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, presenter))
				.isInstanceOf(InvalidaNotificationStateException.class)
				.hasMessage("Invalid email format."));

		then(emailSendGateway).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenEmailAlreadySentForTrigger_whenSending_thenPresentsItWithoutSendingAgain(){
		OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(TRIGGER_ID, RECIPIENT, ORDER_NUMBER,
				TENANT_NAME, CUSTOMER_NAME, SERVICE_NAME, TOTAL_PRICE, COMPLETED_AT, TIME_ZONE);
		EmailNotification sent = EmailNotification.compose(EmailType.ORDER_COMPLETED, TRIGGER_ID, new Email(RECIPIENT),
				new Subject("QLaundry Order Completed - " + ORDER_NUMBER)).markSent();
		willReturn(Optional.of(sent)).given(emailHistoryGateway).findByReferenceId(TRIGGER_ID);

		useCase.execute(request, presenter);

		then(presenter).should().present(new OrderCompletedEmailResponse(sent));
		then(composer).shouldHaveNoInteractions();
		then(emailSendGateway).shouldHaveNoInteractions();
		then(emailHistoryGateway).should(never()).save(any(EmailNotification.class));
	}

	@Test
	void givenNewTrigger_whenSending_thenComposesSendsAndRecordsTheEmail(){
		OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(TRIGGER_ID, RECIPIENT, ORDER_NUMBER,
				TENANT_NAME, CUSTOMER_NAME, SERVICE_NAME, TOTAL_PRICE, COMPLETED_AT, TIME_ZONE);
		willReturn(Optional.empty()).given(emailHistoryGateway).findByReferenceId(anyString());
		willReturn("<html>done</html>").given(composer).compose(request);
		willAnswer(invocation -> invocation.getArgument(0)).given(emailHistoryGateway).save(any(EmailNotification.class));

		useCase.execute(request, presenter);

		then(emailSendGateway).should().send(notificationCaptor.capture(), contentCaptor.capture());
		then(presenter).should().present(any(OrderCompletedEmailResponse.class));

		EmailNotification notification = notificationCaptor.getValue();
		thenSoftly(softly -> {
			softly.then(notification.typeValue()).isEqualTo(EmailType.ORDER_COMPLETED.name());
			softly.then(notification.referenceId()).isEqualTo(TRIGGER_ID);
			softly.then(notification.recipientValue()).isEqualTo(RECIPIENT);
			softly.then(notification.subjectValue()).isEqualTo("QLaundry Order Completed - " + ORDER_NUMBER);
			softly.then(contentCaptor.getValue().value()).isEqualTo("<html>done</html>");
		});
	}

	@Test
	void givenNewTrigger_whenSending_thenSavesTheEmailMarkedSent(){
		OrderCompletedEmailRequest request = new OrderCompletedEmailRequest(TRIGGER_ID, RECIPIENT, ORDER_NUMBER,
				null, CUSTOMER_NAME, SERVICE_NAME, TOTAL_PRICE, COMPLETED_AT, TIME_ZONE);
		willReturn(Optional.empty()).given(emailHistoryGateway).findByReferenceId(anyString());
		willReturn("<html>done</html>").given(composer).compose(request);
		willAnswer(invocation -> invocation.getArgument(0)).given(emailHistoryGateway).save(notificationCaptor.capture());

		useCase.execute(request, presenter);

		thenSoftly(softly -> softly.then(notificationCaptor.getValue().sentAt()).isNotNull());
	}

}

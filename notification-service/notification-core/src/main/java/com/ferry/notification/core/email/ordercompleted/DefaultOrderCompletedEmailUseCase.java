package com.ferry.notification.core.email.ordercompleted;

import com.ferry.notification.core.email.history.EmailHistoryGateway;
import com.ferry.notification.core.email.send.EmailSendGateway;
import com.ferry.notification.domain.Content;
import com.ferry.notification.domain.Email;
import com.ferry.notification.domain.EmailNotification;
import com.ferry.notification.domain.EmailType;
import com.ferry.notification.domain.Subject;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderCompletedEmailUseCase implements OrderCompletedEmailUseCase{
	private static final String SUBJECT = "QLaundry Order Completed - ";

	private final OrderCompletedEmailComposer composer;
	private final EmailSendGateway emailSendGateway;
	private final EmailHistoryGateway emailHistoryGateway;

	@Override
	public void execute(OrderCompletedEmailRequest request, OrderCompletedEmailPresenter presenter){
		request.validate();
		Optional<EmailNotification> sent = emailHistoryGateway.findByReferenceId(request.triggerId())
				.filter(e -> e.sentAt() != null);
		if(sent.isPresent()){
			presenter.present(new OrderCompletedEmailResponse(sent.get()));
			return;
		}
		Content content = new Content(composer.compose(request));
		EmailNotification notification = EmailNotification.compose(EmailType.ORDER_COMPLETED,
				request.triggerId(), new Email(request.recipient()),
				new Subject(SUBJECT + request.orderNumber()));
		emailSendGateway.send(notification, content);
		EmailNotification saved = emailHistoryGateway.save(notification.markSent());
		presenter.present(new OrderCompletedEmailResponse(saved));
	}

}

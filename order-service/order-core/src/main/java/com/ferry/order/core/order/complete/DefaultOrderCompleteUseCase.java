package com.ferry.order.core.order.complete;

import com.ferry.order.core.analytics.OrderAnalyticsEvent;
import com.ferry.order.core.analytics.OrderAnalyticsPublisher;
import com.ferry.order.core.analytics.OrderAnalyticsMessage;
import com.ferry.order.core.email.OrderCompletedEmailMessage;
import com.ferry.order.core.email.OrderEmailDraft;
import com.ferry.order.core.email.OrderEmailPublisher;
import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachment;
import com.ferry.order.domain.attachment.OrderAttachmentFile;
import com.ferry.order.domain.attachment.OrderAttachmentKey;
import com.ferry.order.domain.attachment.OrderAttachmentObject;
import com.ferry.order.domain.attachment.OrderAttachmentType;
import com.ferry.order.domain.common.exception.InvalidOrderAttachmentException;
import com.ferry.order.domain.analytics.OrderAnalyticsEventType;
import com.ferry.order.domain.common.Note;
import com.ferry.order.domain.common.exception.NotFoundException;
import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.order.OrderId;
import com.ferry.order.domain.order.OrderStatus;
import com.ferry.order.domain.order.PaymentMethod;
import com.ferry.order.domain.order.PaymentStatus;
import com.ferry.order.domain.tenant.TenantId;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Agustus 2026      *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderCompleteUseCase implements OrderCompleteUseCase{
	private final OrderCompleteGateway gateway;
	private final OrderAnalyticsPublisher publisher;
	private final OrderAttachmentStorage attachmentStorage;
	private final OrderEmailPublisher emailPublisher;

	@Override
	public void execute(OrderCompleteRequest request, OrderAuthPrincipal principal, OrderCompletePresenter presenter){
		request.validate();
		OrderId orderId = new OrderId(request.orderId());
		TenantId tenantId = new TenantId(principal.tenantId());
		Order order = gateway.findById(orderId, tenantId)
				.orElseThrow(() -> new NotFoundException("Order Not Found"));
		Note staffNotes = request.staffNotes() == null || request.staffNotes().isBlank()
				? null : new Note(request.staffNotes());
		Order completed = order.changeStatus(OrderStatus.COMPLETED, staffNotes, principal.userId());
		if(completed.paymentMethod() == PaymentMethod.CASH && completed.paymentStatus() == PaymentStatus.UNPAID){
			completed = completed.markPaid(principal.userId());
		}
		Optional<OrderAttachment> proof = proof(request.proofKey(), order.id(), tenantId, principal);
		Order saved = gateway.save(completed);
		proof.ifPresent(gateway::save);
		publisher.publish(publisher.save(OrderAnalyticsEvent.order(OrderAnalyticsEventType.ORDER_STATUS_CHANGED,
				OrderAnalyticsMessage.from(saved, gateway.findItemsByOrderId(orderId),
						gateway.findPromotionsByOrderId(orderId)), principal.userId())));
		if(saved.customerEmail() != null){
			emailPublisher.publish(emailPublisher.save(OrderEmailDraft.orderCompleted(
					OrderCompletedEmailMessage.from(saved, principal), saved.customerEmail(), principal.userId())));
		}
		presenter.present(new OrderCompleteResponse(saved));
	}

	private Optional<OrderAttachment> proof(String proofKey, String orderId, TenantId tenantId,
	                                        OrderAuthPrincipal principal){
		if(proofKey == null || proofKey.isBlank()){
			return Optional.empty();
		}
		OrderAttachmentKey key = OrderAttachmentKey.within(OrderAttachmentKey.folder(tenantId.value()), proofKey.trim());
		if(gateway.isAttached(key)){
			throw new InvalidOrderAttachmentException("This photo is already attached to an order");
		}
		OrderAttachmentObject stored = attachmentStorage.find(key.value())
				.orElseThrow(() -> new NotFoundException("Photo upload not found"));
		new OrderAttachmentFile(stored.contentType(), stored.contentLength());
		return Optional.of(OrderAttachment.attach(orderId, OrderAttachmentType.COMPLETION_PROOF, key,
				stored.versionId(), principal.userId()));
	}

}

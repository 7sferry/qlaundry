package com.ferry.order.core.order.detail;

import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachment;
import com.ferry.order.domain.common.exception.NotFoundException;
import com.ferry.order.domain.common.exception.OrderAttachmentStorageException;
import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.order.OrderId;
import com.ferry.order.domain.order.OrderItem;
import com.ferry.order.domain.order.OrderMachine;
import com.ferry.order.domain.order.OrderPromotion;
import com.ferry.order.domain.order.OrderStaff;
import com.ferry.order.domain.tenant.TenantId;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Agustus 2026      *
 ************************/

@Slf4j
@RequiredArgsConstructor
public class DefaultOrderDetailUseCase implements OrderDetailUseCase{
	private final OrderDetailGateway gateway;
	private final OrderAttachmentStorage attachmentStorage;

	@Override
	public void execute(OrderDetailRequest request, OrderAuthPrincipal principal, OrderDetailPresenter presenter){
		request.validate();
		OrderId orderId = new OrderId(request.orderId());
		TenantId tenantId = new TenantId(principal.tenantId());
		Order order = gateway.findById(orderId, tenantId)
				.orElseThrow(() -> new NotFoundException("Order Not Found"));
		List<OrderItem> items = gateway.findItemsByOrderId(orderId);
		List<OrderPromotion> promotions = gateway.findPromotionsByOrderId(orderId);
		List<OrderMachine> machines = gateway.findMachinesByOrderId(orderId);
		List<OrderStaff> staffs = gateway.findStaffsByOrderId(orderId);
		List<OrderDetailAttachment> attachments = gateway.findAttachmentsByOrderId(orderId).stream()
				.map(attachment -> new OrderDetailAttachment(attachment, downloadUrl(attachment)))
				.toList();
		presenter.present(new OrderDetailResponse(order, items, promotions, machines, staffs, attachments));
	}

	private String downloadUrl(OrderAttachment attachment){
		try{
			return attachmentStorage.presignDownload(attachment.objectKey());
		}catch(OrderAttachmentStorageException e){
			log.atWarn().setCause(e).log(() -> "Failed to sign the download url of order photo " + attachment.id());
			return null;
		}
	}

}

package com.ferry.order.gateway.order;

import com.ferry.order.core.order.detail.OrderDetailGateway;
import com.ferry.order.domain.attachment.OrderAttachment;
import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.order.OrderId;
import com.ferry.order.domain.order.OrderItem;
import com.ferry.order.domain.order.OrderMachine;
import com.ferry.order.domain.order.OrderPromotion;
import com.ferry.order.domain.order.OrderStaff;
import com.ferry.order.domain.tenant.TenantId;
import com.ferry.order.gateway.order.entity.OrderAttachmentJpa;
import com.ferry.order.gateway.order.entity.OrderItemJpa;
import com.ferry.order.gateway.order.entity.OrderJpa;
import com.ferry.order.gateway.order.entity.OrderMachineJpa;
import com.ferry.order.gateway.order.entity.OrderPromotionJpa;
import com.ferry.order.gateway.order.entity.OrderStaffJpa;
import com.ferry.order.gateway.order.repository.OrderAttachmentJpaRepository;
import com.ferry.order.gateway.order.repository.OrderItemJpaRepository;
import com.ferry.order.gateway.order.repository.OrderJpaRepository;
import com.ferry.order.gateway.order.repository.OrderMachineJpaRepository;
import com.ferry.order.gateway.order.repository.OrderPromotionJpaRepository;
import com.ferry.order.gateway.order.repository.OrderStaffJpaRepository;
import com.ferry.utils.crypto.CryptoTool;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Agustus 2026      *
 ************************/

@RequiredArgsConstructor
public class JpaOrderDetailGateway implements OrderDetailGateway{
	private final OrderJpaRepository orderJpaRepository;
	private final OrderItemJpaRepository orderItemJpaRepository;
	private final OrderPromotionJpaRepository orderPromotionJpaRepository;
	private final OrderMachineJpaRepository orderMachineJpaRepository;
	private final OrderStaffJpaRepository orderStaffJpaRepository;
	private final CryptoTool cryptoTool;
	private final OrderAttachmentJpaRepository orderAttachmentJpaRepository;

	@Override
	public List<OrderAttachment> findAttachmentsByOrderId(OrderId orderId){
		return orderAttachmentJpaRepository.findByOrderIdAndDeletedIsFalseOrderById(orderId.value()).stream()
				.map(OrderAttachmentJpa::construct)
				.toList();
	}

	@Override
	public Optional<Order> findById(OrderId orderId, TenantId tenantId){
		return orderJpaRepository.findByIdAndTenantIdAndDeletedIsFalse(orderId.value(), tenantId.value())
				.map(entity -> OrderJpa.construct(entity, cryptoTool));
	}

	@Override
	public List<OrderItem> findItemsByOrderId(OrderId orderId){
		return orderItemJpaRepository.findByOrderIdAndDeletedIsFalseOrderById(orderId.value()).stream()
				.map(OrderItemJpa::construct)
				.toList();
	}

	@Override
	public List<OrderPromotion> findPromotionsByOrderId(OrderId orderId){
		return orderPromotionJpaRepository.findByOrderIdAndDeletedIsFalseOrderById(orderId.value()).stream()
				.map(OrderPromotionJpa::construct)
				.toList();
	}

	@Override
	public List<OrderMachine> findMachinesByOrderId(OrderId orderId){
		return orderMachineJpaRepository.findByOrderIdAndDeletedIsFalseOrderById(orderId.value()).stream()
				.map(OrderMachineJpa::construct)
				.toList();
	}

	@Override
	public List<OrderStaff> findStaffsByOrderId(OrderId orderId){
		return orderStaffJpaRepository.findByOrderIdAndDeletedIsFalseOrderById(orderId.value()).stream()
				.map(OrderStaffJpa::construct)
				.toList();
	}

}

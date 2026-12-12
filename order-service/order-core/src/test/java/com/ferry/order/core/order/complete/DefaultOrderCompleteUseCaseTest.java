package com.ferry.order.core.order.complete;

import com.ferry.order.core.analytics.OrderAnalyticsEvent;
import com.ferry.order.core.analytics.OrderAnalyticsPublisher;
import com.ferry.order.core.analytics.OrderAnalyticsMessage;
import com.ferry.order.core.email.OrderCompletedEmailMessage;
import com.ferry.order.core.email.OrderEmailDraft;
import com.ferry.order.core.email.OrderEmailPublisher;
import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachment;
import com.ferry.order.domain.attachment.OrderAttachmentKey;
import com.ferry.order.domain.attachment.OrderAttachmentObject;
import com.ferry.order.domain.attachment.OrderAttachmentType;
import com.ferry.order.domain.analytics.OrderAnalyticsAggregate;
import com.ferry.order.domain.analytics.OrderAnalyticsEventType;
import com.ferry.order.domain.common.Email;
import com.ferry.order.domain.common.FullName;
import com.ferry.order.domain.common.Money;
import com.ferry.order.domain.common.Phone;
import com.ferry.order.domain.common.exception.InvalidOrderAttachmentException;
import com.ferry.order.domain.common.exception.InvalidOrderStatusException;
import com.ferry.order.domain.common.exception.NotFoundException;
import com.ferry.order.domain.email.OrderEmailTrigger;
import com.ferry.order.domain.email.OrderEmailTriggerType;
import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.order.OrderId;
import com.ferry.order.domain.order.OrderNumber;
import com.ferry.order.domain.order.OrderPriority;
import com.ferry.order.domain.order.OrderStatus;
import com.ferry.order.domain.order.PaymentMethod;
import com.ferry.order.domain.order.PaymentStatus;
import com.ferry.order.domain.service.ServiceUnit;
import com.ferry.order.domain.staff.StaffRole;
import com.ferry.order.domain.tenant.TenantId;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;

/************************
 * Made by [MR Ferry™]  *
 * on Agustus 2026      *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultOrderCompleteUseCaseTest{

	private static final String TENANT_ID = "01TENANTKENANGA0000000000";
	private static final String STAFF_ID = "01STAFFBUDIHARTONO0000000";
	private static final String ORDER_ID = "01ORDERSETRIKA00000000000";
	private static final String ORDER_NUMBER = "INV-20260818-4KX9QP";
	private static final String PROOF_KEY = "order/attachment/" + TENANT_ID + "/01JPROOFKENANGA0000000000.webp";

	@Mock
	OrderCompleteGateway gateway;
	@Mock
	OrderAnalyticsPublisher publisher;
	@Mock
	OrderAttachmentStorage attachmentStorage;
	@Mock
	OrderEmailPublisher emailPublisher;
	@Captor
	ArgumentCaptor<OrderEmailDraft> emailCaptor;
	@Captor
	ArgumentCaptor<OrderAttachment> attachmentCaptor;
	@Captor
	ArgumentCaptor<OrderAnalyticsEvent> analyticsCaptor;
	@InjectMocks
	DefaultOrderCompleteUseCase useCase;
	@Mock
	OrderCompletePresenter presenter;
	@Captor
	ArgumentCaptor<Order> orderCaptor;
	@Captor
	ArgumentCaptor<OrderCompleteResponse> responseCaptor;

	@Test
	void givenBlankOrderId_thenThrowsConstraintViolationException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderCompleteRequest(" ", null, null), principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
	}

	@Test
	void givenOrderNotFound_thenThrowsNotFoundException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		willReturn(Optional.empty()).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderCompleteRequest(ORDER_ID, null, null), principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Order Not Found"));

		then(gateway).should(never())
				.save(any(Order.class));
		then(presenter).should(never())
				.present(any(OrderCompleteResponse.class));
	}

	@Test
	void givenPendingOrder_thenCompletingItThrowsInvalidOrderStatusException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("rangga saputra"))
				.customerPhone(new Phone("+6281299887766"))
				.serviceId("01SERVICESETRIKA000000000")
				.serviceName("Setrika Satuan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(5000L))
				.quantity(6)
				.subtotal(Money.of(30000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(30000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.UNPAID)
				.status(OrderStatus.PENDING)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderCompleteRequest(ORDER_ID, null, null), principal, presenter))
				.isInstanceOf(InvalidOrderStatusException.class)
				.hasMessage("Cannot change order status from PENDING to COMPLETED"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenReadyOrder_thenCompletesItAndStampsCompletedAt(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("rangga saputra"))
				.customerPhone(new Phone("+6281299887766"))
				.serviceId("01SERVICESETRIKA000000000")
				.serviceName("Setrika Satuan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(5000L))
				.quantity(6)
				.subtotal(Money.of(30000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(30000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.UNPAID)
				.status(OrderStatus.READY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0)).given(gateway)
				.save(any(Order.class));
		willReturn(com.ferry.order.domain.analytics.OrderAnalyticsEvent.create(OrderAnalyticsAggregate.ORDER, OrderAnalyticsEventType.ORDER_STATUS_CHANGED,
				TENANT_ID, ORDER_ID, 1, "{}", STAFF_ID)).given(publisher)
				.save(any(OrderAnalyticsEvent.class));

		useCase.execute(new OrderCompleteRequest(ORDER_ID, "handed over at the counter", null), principal, presenter);

		then(publisher).should()
				.save(analyticsCaptor.capture());
		then(publisher).should()
				.publish(any(com.ferry.order.domain.analytics.OrderAnalyticsEvent.class));
		then(gateway).should()
				.findById(eq(new OrderId(ORDER_ID)), eq(new TenantId(TENANT_ID)));
		then(gateway).should()
				.save(orderCaptor.capture());
		then(presenter).should()
				.present(responseCaptor.capture());

		Order saved = orderCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(analyticsCaptor.getValue().type()).isEqualTo(OrderAnalyticsEventType.ORDER_STATUS_CHANGED);
			softly.then(analyticsCaptor.getValue().aggregate()).isEqualTo(OrderAnalyticsAggregate.ORDER);
			softly.then(((OrderAnalyticsMessage) analyticsCaptor.getValue().payload()).completedAt())
					.isNotNull();
			softly.then(saved.status()).isEqualTo(OrderStatus.COMPLETED);
			softly.then(saved.completedAt()).isNotNull();
			softly.then(saved.paymentStatus()).isEqualTo(PaymentStatus.PAID);
			softly.then(saved.staffNotesValue()).isEqualTo("handed over at the counter");
			softly.then(saved.updatedBy()).isEqualTo(STAFF_ID);
			softly.then(responseCaptor.getValue().order().status()).isEqualTo(OrderStatus.COMPLETED);
		});
	}

	@Test
	void givenCustomerWithEmail_whenCompleting_thenQueuesTheOrderCompletedEmail(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.tenantName("Laundry Kenanga")
				.timeZone(ZoneId.of("Asia/Makassar"))
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("dewi lestari"))
				.customerPhone(new Phone("+6281344556677"))
				.customerEmail(new Email("dewi.lestari@mailku.id"))
				.serviceId("01SERVICEKILOAN0000000000")
				.serviceName("Cuci Kiloan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(8000L))
				.quantity(4)
				.subtotal(Money.of(32000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(32000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.PAID)
				.status(OrderStatus.READY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderEmailTrigger trigger = OrderEmailTrigger.create(OrderEmailTriggerType.ORDER_COMPLETED, TENANT_ID,
				ORDER_ID, new Email("dewi.lestari@mailku.id"), "{}", STAFF_ID);
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0)).given(gateway)
				.save(any(Order.class));
		willReturn(trigger).given(emailPublisher)
				.save(any(OrderEmailDraft.class));

		useCase.execute(new OrderCompleteRequest(ORDER_ID, null, null), principal, presenter);

		then(emailPublisher).should()
				.save(emailCaptor.capture());
		then(emailPublisher).should()
				.publish(trigger);

		OrderEmailDraft draft = emailCaptor.getValue();
		OrderCompletedEmailMessage message = (OrderCompletedEmailMessage) draft.payload();

		thenSoftly(softly -> {
			softly.then(draft.type()).isEqualTo(OrderEmailTriggerType.ORDER_COMPLETED);
			softly.then(draft.tenantId()).isEqualTo(TENANT_ID);
			softly.then(draft.referenceId()).isEqualTo(ORDER_ID);
			softly.then(draft.recipient().value()).isEqualTo("dewi.lestari@mailku.id");
			softly.then(draft.actor()).isEqualTo(STAFF_ID);
			softly.then(message.orderNumber()).isEqualTo(ORDER_NUMBER);
			softly.then(message.tenantName()).isEqualTo("Laundry Kenanga");
			softly.then(message.customerName()).isEqualTo("dewi lestari");
			softly.then(message.serviceName()).isEqualTo("Cuci Kiloan");
			softly.then(message.totalPrice()).isEqualByComparingTo("32000");
			softly.then(message.completedAt()).isPositive();
			softly.then(message.timeZone()).isEqualTo("Asia/Makassar");
		});
	}

	@Test
	void givenWalkInWithoutEmail_whenCompleting_thenQueuesNoEmail(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.tenantName("Laundry Kenanga")
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("agus salim"))
				.customerPhone(new Phone("+6281566778899"))
				.serviceId("01SERVICESETRIKA000000000")
				.serviceName("Setrika Satuan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(5000L))
				.quantity(2)
				.subtotal(Money.of(10000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(10000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.PAID)
				.status(OrderStatus.READY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0)).given(gateway)
				.save(any(Order.class));

		useCase.execute(new OrderCompleteRequest(ORDER_ID, null, null), principal, presenter);

		then(emailPublisher).shouldHaveNoInteractions();
		then(presenter).should()
				.present(any(OrderCompleteResponse.class));
	}

	@Test
	void givenAlreadyPaidCashOrder_thenCompletesItWithoutPayingAgain(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("sinta maharani"))
				.customerPhone(new Phone("+6281355667788"))
				.serviceId("01SERVICEBEDCOVER00000000")
				.serviceName("Cuci Bed Cover")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(45000L))
				.quantity(1)
				.subtotal(Money.of(45000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(45000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.PAID)
				.status(OrderStatus.OUT_FOR_DELIVERY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(172800))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0)).given(gateway)
				.save(any(Order.class));
		willReturn(com.ferry.order.domain.analytics.OrderAnalyticsEvent.create(OrderAnalyticsAggregate.ORDER, OrderAnalyticsEventType.ORDER_STATUS_CHANGED,
				TENANT_ID, ORDER_ID, 1, "{}", STAFF_ID)).given(publisher)
				.save(any(OrderAnalyticsEvent.class));

		useCase.execute(new OrderCompleteRequest(ORDER_ID, null, null), principal, presenter);

		then(gateway).should()
				.save(orderCaptor.capture());

		thenSoftly(softly -> {
			softly.then(orderCaptor.getValue().status()).isEqualTo(OrderStatus.COMPLETED);
			softly.then(orderCaptor.getValue().paymentStatus()).isEqualTo(PaymentStatus.PAID);
		});
	}

	@Test
	void givenNoProofKey_thenCompletesWithoutAttachingAProof(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("yoga pratama"))
				.customerPhone(new Phone("+6281277001122"))
				.serviceId("01SERVICEKILOAN0000000000")
				.serviceName("Cuci Kiloan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(7000L))
				.quantity(3)
				.subtotal(Money.of(21000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(21000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.PAID)
				.status(OrderStatus.OUT_FOR_DELIVERY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0)).given(gateway)
				.save(any(Order.class));

		useCase.execute(new OrderCompleteRequest(ORDER_ID, null, "  "), principal, presenter);

		then(gateway).should(never())
				.save(any(OrderAttachment.class));
		then(attachmentStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenProofKeyOfAnotherTenant_thenThrowsInvalidOrderAttachmentException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("yoga pratama"))
				.customerPhone(new Phone("+6281277001122"))
				.serviceId("01SERVICEKILOAN0000000000")
				.serviceName("Cuci Kiloan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(7000L))
				.quantity(3)
				.subtotal(Money.of(21000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(21000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.UNPAID)
				.status(OrderStatus.OUT_FOR_DELIVERY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		OrderCompleteRequest request = new OrderCompleteRequest(ORDER_ID, null,
				"order/attachment/01TENANTANGGREK0000000000/01JPROOFANGGREK0000000000.webp");

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("Photo object key does not belong to this tenant"));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenProofAlreadyAttachedToAnOrder_thenThrowsInvalidOrderAttachmentException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("yoga pratama"))
				.customerPhone(new Phone("+6281277001122"))
				.serviceId("01SERVICEKILOAN0000000000")
				.serviceName("Cuci Kiloan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(7000L))
				.quantity(3)
				.subtotal(Money.of(21000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(21000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.UNPAID)
				.status(OrderStatus.OUT_FOR_DELIVERY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willReturn(true).given(gateway)
				.isAttached(any(OrderAttachmentKey.class));

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderCompleteRequest(ORDER_ID, null, PROOF_KEY), principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("This photo is already attached to an order"));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenProofThatWasNeverUploaded_thenThrowsNotFoundException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("yoga pratama"))
				.customerPhone(new Phone("+6281277001122"))
				.serviceId("01SERVICEKILOAN0000000000")
				.serviceName("Cuci Kiloan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(7000L))
				.quantity(3)
				.subtotal(Money.of(21000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(21000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.UNPAID)
				.status(OrderStatus.OUT_FOR_DELIVERY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willReturn(Optional.empty()).given(attachmentStorage)
				.find(anyString());

		thenSoftly(softly -> softly.thenThrownBy(() ->
						useCase.execute(new OrderCompleteRequest(ORDER_ID, null, PROOF_KEY), principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Photo upload not found"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenUploadedProof_thenCompletesTheOrderAndAttachesTheProof(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		Order order = Order.builder()
				.id(ORDER_ID)
				.orderNumber(new OrderNumber(ORDER_NUMBER))
				.tenantId(TENANT_ID)
				.customerName(new FullName("yoga pratama"))
				.customerPhone(new Phone("+6281277001122"))
				.serviceId("01SERVICEKILOAN0000000000")
				.serviceName("Cuci Kiloan")
				.unit(ServiceUnit.ITEM)
				.unitPrice(Money.of(7000L))
				.quantity(3)
				.subtotal(Money.of(21000L))
				.discount(Money.ZERO)
				.totalPrice(Money.of(21000L))
				.priority(OrderPriority.NORMAL)
				.paymentMethod(PaymentMethod.CASH)
				.paymentStatus(PaymentStatus.UNPAID)
				.status(OrderStatus.OUT_FOR_DELIVERY)
				.pickupAt(now)
				.estimatedDeliveryAt(now.plusSeconds(86400))
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		willReturn(Optional.of(order)).given(gateway)
				.findById(any(OrderId.class), any(TenantId.class));
		willReturn(Optional.of(new OrderAttachmentObject("image/webp", 210_944L, "4_zkenanga_proof_v1")))
				.given(attachmentStorage)
				.find(PROOF_KEY);
		willAnswer(invocation -> invocation.<Order>getArgument(0)).given(gateway)
				.save(any(Order.class));

		useCase.execute(new OrderCompleteRequest(ORDER_ID, null, PROOF_KEY), principal, presenter);

		then(gateway).should()
				.save(orderCaptor.capture());
		then(gateway).should()
				.save(attachmentCaptor.capture());

		OrderAttachment proof = attachmentCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(orderCaptor.getValue().status()).isEqualTo(OrderStatus.COMPLETED);
			softly.then(proof.orderId()).isEqualTo(ORDER_ID);
			softly.then(proof.type()).isEqualTo(OrderAttachmentType.COMPLETION_PROOF);
			softly.then(proof.objectKey()).isEqualTo(PROOF_KEY);
			softly.then(proof.versionId()).isEqualTo("4_zkenanga_proof_v1");
			softly.then(proof.createdBy()).isEqualTo(STAFF_ID);
		});
	}

}

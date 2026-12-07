package com.ferry.order.core.order.create;

import com.ferry.order.core.analytics.OrderAnalyticsEvent;
import com.ferry.order.core.analytics.OrderAnalyticsPublisher;
import com.ferry.order.core.analytics.OrderAnalyticsMessage;
import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachment;
import com.ferry.order.domain.attachment.OrderAttachmentKey;
import com.ferry.order.domain.attachment.OrderAttachmentObject;
import com.ferry.order.domain.attachment.OrderAttachmentType;
import com.ferry.order.domain.analytics.OrderAnalyticsAggregate;
import com.ferry.order.domain.analytics.OrderAnalyticsEventType;
import com.ferry.order.domain.common.Money;
import com.ferry.order.domain.common.Note;
import com.ferry.order.domain.common.exception.InvalidOrderAttachmentException;
import com.ferry.order.domain.common.exception.InvalidOrderStateException;
import com.ferry.order.domain.common.exception.NotFoundException;
import com.ferry.order.domain.common.exception.PromotionUnavailableException;
import com.ferry.order.domain.order.ClothingType;
import com.ferry.order.domain.order.Order;
import com.ferry.order.domain.order.OrderItem;
import com.ferry.order.domain.order.OrderPriority;
import com.ferry.order.domain.order.OrderPromotion;
import com.ferry.order.domain.order.OrderPromotionSaga;
import com.ferry.order.domain.order.OrderPromotionSagaStatus;
import com.ferry.order.domain.order.OrderStatus;
import com.ferry.order.domain.order.PaymentMethod;
import com.ferry.order.domain.order.PaymentStatus;
import com.ferry.order.domain.service.LaundryService;
import com.ferry.order.domain.service.LaundryServiceId;
import com.ferry.order.domain.service.ServiceCategory;
import com.ferry.order.domain.service.ServiceUnit;
import com.ferry.order.domain.staff.StaffRole;
import com.ferry.order.domain.tenant.TenantId;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

/************************
 * Made by [MR Ferry™]  *
 * on Agustus 2026      *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultOrderCreateUseCaseTest{

	private static final String TENANT_ID = "01TENANTMELATI000000000000";
	private static final String STAFF_ID = "01STAFFSARIWIJAYA000000000";
	private static final String SERVICE_ID = "01SERVICEKILOAN00000000000";
	private static final String ORDER_ID = "01ORDERKILOAN0000000000000";
	private static final String PROMOTION_ID = "01PROMOHEMATLEBARAN0000000";
	private static final String CUSTOMER_NAME = "intan permata";
	private static final String CUSTOMER_PHONE = "+6281355501234";
	private static final String PHOTO_FOLDER = "order/attachment/" + TENANT_ID + "/";
	private static final String PHOTO_KEY_FRONT = PHOTO_FOLDER + "01JPHOTOMELATIFRONT0000000.webp";
	private static final String PHOTO_KEY_BACK = PHOTO_FOLDER + "01JPHOTOMELATIBACK00000000.webp";
	private static final String PHOTO_KEY_LABEL = PHOTO_FOLDER + "01JPHOTOMELATILABEL0000000.webp";
	private static final String PHOTO_KEY_STAIN = PHOTO_FOLDER + "01JPHOTOMELATISTAIN0000000.webp";

	@Mock
	OrderCreateGateway gateway;
	@Mock
	OrderCustomerGateway customerGateway;
	@Mock
	OrderPromotionGateway promotionGateway;
	@Mock
	OrderAnalyticsPublisher publisher;
	@Mock
	OrderAttachmentStorage attachmentStorage;
	@Captor
	ArgumentCaptor<OrderAttachment> attachmentCaptor;
	@InjectMocks
	DefaultOrderCreateUseCase useCase;
	@Mock
	OrderCreatePresenter presenter;
	@Captor
	ArgumentCaptor<Order> orderCaptor;
	@Captor
	ArgumentCaptor<OrderAnalyticsEvent> analyticsCaptor;
	@Captor
	ArgumentCaptor<OrderItem> itemCaptor;
	@Captor
	ArgumentCaptor<OrderCreateResponse> responseCaptor;
	@Captor
	ArgumentCaptor<PromotionRedemptionHttpRequest> redemptionCaptor;
	@Captor
	ArgumentCaptor<OrderPromotion> orderPromotionCaptor;
	@Captor
	ArgumentCaptor<PromotionReleaseHttpRequest> releaseCaptor;
	@Captor
	ArgumentCaptor<OrderPromotionSaga> sagaCaptor;

	@Test
	void givenBlankCustomerName_thenThrowsConstraintViolationException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, "  ", CUSTOMER_PHONE, null, null, SERVICE_ID,
				List.of(), 1, null, null, null, null, null, null, null, null, null, null);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(gateway).shouldHaveNoInteractions();
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));
	}

	@Test
	void givenUnknownService_thenThrowsNotFoundException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.empty()).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Service Not Found"));

		then(gateway).should(never())
				.save(any(Order.class));
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));
	}

	@Test
	void givenInactiveService_thenThrowsInvalidOrderStateException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Setrika Satuan")
				.description(new Note("iron only"))
				.pricePerUnit(Money.of(5000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.IRON)
				.estimatedHours(24)
				.expressHours(12)
				.expressMultiplier(1.0d)
				.popular(false)
				.active(false)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 4, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderStateException.class)
				.hasMessage("Service is no longer available"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenPerKgServiceWithoutWeight_thenThrowsInvalidOrderStateException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderStateException.class)
				.hasMessage("Weight in kg is required for a per-kg service"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenDiscountLargerThanSubtotal_thenThrowsInvalidOrderStateException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 2.0d, new BigDecimal("99000"), null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderStateException.class)
				.hasMessage("Discount must not exceed the subtotal"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenCustomerOfAnotherTenant_thenThrowsNotFoundException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest("01CUSTOMEROUTSIDER00000000", CUSTOMER_NAME,
				CUSTOMER_PHONE, null, null, SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, null,
				null, null);
		willReturn(false).given(customerGateway)
				.belongsToTenant(any(CustomerVerificationHttpRequest.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Customer Not Found"));

		then(customerGateway).should()
				.belongsToTenant(eq(new CustomerVerificationHttpRequest("01CUSTOMEROUTSIDER00000000", TENANT_ID)));
		then(gateway).shouldHaveNoInteractions();
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));
	}

	@Test
	void givenWalkInOrderWithoutCustomerId_thenSkipsCustomerVerification(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Sepatu")
				.description(new Note("shoe wash"))
				.pricePerUnit(Money.of(25000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(36)
				.expressHours(18)
				.expressMultiplier(1.75d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest("   ", CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(customerGateway).shouldHaveNoInteractions();
		then(gateway).should()
				.save(orderCaptor.capture());

		thenSoftly(softly -> softly.then(orderCaptor.getValue().customerId()).isNull());
	}

	@Test
	void givenExpressOrderWithDiscount_thenPricesWithMultiplierAndSubtractsDiscount(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE,
				"intan@laundry.test", "Jl. Melati No. 9", SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 3.5d, new BigDecimal("750"),
				OrderPriority.EXPRESS, PaymentMethod.CASH, null, null, "please separate the whites", null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should()
				.findServiceById(eq(new LaundryServiceId(SERVICE_ID)), eq(new TenantId(TENANT_ID)));
		then(gateway).should()
				.save(orderCaptor.capture());
		then(presenter).should()
				.present(responseCaptor.capture());

		Order saved = orderCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(saved.subtotal().value()).isEqualByComparingTo(new BigDecimal("36750.00"));
			softly.then(saved.discount().value()).isEqualByComparingTo(new BigDecimal("750.00"));
			softly.then(saved.totalPrice().value()).isEqualByComparingTo(new BigDecimal("36000.00"));
			softly.then(saved.weightKg()).isEqualTo(3.5d);
			softly.then(saved.priority()).isEqualTo(OrderPriority.EXPRESS);
			softly.then(saved.paymentMethod()).isEqualTo(PaymentMethod.CASH);
			softly.then(saved.paymentStatus()).isEqualTo(PaymentStatus.UNPAID);
			softly.then(saved.status()).isEqualTo(OrderStatus.PENDING);
			softly.then(saved.serviceName()).isEqualTo("Cuci Kiloan Reguler");
			softly.then(saved.unitPrice().value()).isEqualByComparingTo(new BigDecimal("7000.00"));
			softly.then(saved.customerEmailValue()).isEqualTo("intan@laundry.test");
			softly.then(saved.orderNumberValue()).startsWith("INV-");
			softly.then(saved.estimatedDeliveryAt()).isEqualTo(saved.pickupAt().plusSeconds(24 * 3600L));
			softly.then(responseCaptor.getValue().order().id()).isEqualTo(ORDER_ID);
		});
	}

	@Test
	void givenExpressOrderOnServiceWithoutExpress_thenThrowsInvalidOrderStateException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Karpet")
				.description(new Note("carpet wash, no rush option"))
				.pricePerUnit(Money.of(15000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.SPECIALTY)
				.estimatedHours(96)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, "dimas anggara", "+6281399907777", null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.OTHER, "Karpet", 1)), 1, null, null,
				OrderPriority.EXPRESS, PaymentMethod.CASH, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderStateException.class)
				.hasMessage("This service does not offer express"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenNormalOrderOnServiceWithoutExpress_thenUsesTheEstimatedHours(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Karpet")
				.description(new Note("carpet wash, no rush option"))
				.pricePerUnit(Money.of(15000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.SPECIALTY)
				.estimatedHours(96)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, "dimas anggara", "+6281399907777", null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.OTHER, "Karpet", 1)), 2, null, null,
				OrderPriority.NORMAL, PaymentMethod.CASH, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should()
				.save(orderCaptor.capture());

		Order saved = orderCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(saved.subtotal().value()).isEqualByComparingTo(new BigDecimal("30000.00"));
			softly.then(saved.estimatedDeliveryAt()).isEqualTo(saved.pickupAt().plusSeconds(96 * 3600L));
		});
	}

	@Test
	void givenExhaustedPromoCode_thenThrowsInvalidOrderStateException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 2.0d, null, null, null, null, null, null, List.of("HEMAT10"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(false, "Promotion has reached its usage limit", null,
				null, null))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderStateException.class)
				.hasMessage("Promotion has reached its usage limit"));

		then(gateway).should(never())
				.save(any(Order.class));
		then(promotionGateway).should(never())
				.release(any(PromotionReleaseHttpRequest.class));
		then(promotionGateway).should()
				.openSaga(any(OrderPromotionSaga.class));
		then(promotionGateway).should()
				.markSagaReleased(sagaCaptor.capture());
		then(promotionGateway).should(never())
				.markSagaCommittedAfterCommit(any(OrderPromotionSaga.class));

		thenSoftly(softly -> {
			softly.then(sagaCaptor.getValue().status()).isEqualTo(OrderPromotionSagaStatus.RELEASED);
			softly.then(sagaCaptor.getValue().tenantId()).isEqualTo(TENANT_ID);
			softly.then(sagaCaptor.getValue().updatedBy()).isEqualTo(STAFF_ID);
		});
	}

	@Test
	void givenPromoCode_thenAddsTheGrantedDiscountOnTopOfTheManualOne(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 2.0d, new BigDecimal("1000"), null, null, null, null, null,
				List.of(" hemat10 "), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID, "HEMAT10",
				new BigDecimal("2000")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));
		willAnswer(invocation -> invocation.<OrderPromotion>getArgument(0)).given(gateway)
				.save(any(OrderPromotion.class));

		useCase.execute(request, principal, presenter);

		then(promotionGateway).should()
				.redeem(redemptionCaptor.capture());
		then(gateway).should()
				.save(orderCaptor.capture());
		then(gateway).should()
				.save(orderPromotionCaptor.capture());
		then(presenter).should()
				.present(responseCaptor.capture());

		Order saved = orderCaptor.getValue();
		PromotionRedemptionHttpRequest redemption = redemptionCaptor.getValue();
		OrderPromotion orderPromotion = orderPromotionCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(redemption.codes()).containsExactly("hemat10");
			softly.then(redemption.tenantId()).isEqualTo(TENANT_ID);
			softly.then(redemption.redeemedBy()).isEqualTo(STAFF_ID);
			softly.then(redemption.referenceId()).isEqualTo(saved.orderNumberValue());
			softly.then(redemption.subtotal()).isEqualByComparingTo(new BigDecimal("14000.00"));
			softly.then(orderPromotion.orderId()).isEqualTo(ORDER_ID);
			softly.then(orderPromotion.promotionId()).isEqualTo(PROMOTION_ID);
			softly.then(orderPromotion.code()).isEqualTo("HEMAT10");
			softly.then(orderPromotion.discountAmount().value()).isEqualByComparingTo(new BigDecimal("2000.00"));
			softly.then(orderPromotion.createdBy()).isEqualTo(STAFF_ID);
			softly.then(saved.discount().value()).isEqualByComparingTo(new BigDecimal("3000.00"));
			softly.then(saved.totalPrice().value()).isEqualByComparingTo(new BigDecimal("11000.00"));
			softly.then(responseCaptor.getValue().promotions()).hasSize(1);
		});
	}

	@Test
	void givenAPromoDiscountLargerThanWhatIsLeftToDiscount_thenGrantsOnlyTheRemainder(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Setrika Satuan")
				.description(new Note("iron only"))
				.pricePerUnit(Money.of(5000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.IRON)
				.estimatedHours(24)
				.expressHours(12)
				.expressMultiplier(1.0d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, new BigDecimal("8000"), null, null, null, null, null,
				List.of("HEMAT10"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID, "HEMAT10",
				new BigDecimal("5000")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));
		willAnswer(invocation -> invocation.<OrderPromotion>getArgument(0)).given(gateway)
				.save(any(OrderPromotion.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should()
				.save(orderCaptor.capture());
		then(gateway).should()
				.save(orderPromotionCaptor.capture());

		Order saved = orderCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(saved.subtotal().value()).isEqualByComparingTo(new BigDecimal("10000.00"));
			softly.then(orderPromotionCaptor.getValue().discountAmount().value())
					.isEqualByComparingTo(new BigDecimal("2000.00"));
			softly.then(saved.discount().value()).isEqualByComparingTo(new BigDecimal("10000.00"));
			softly.then(saved.totalPrice().value()).isEqualByComparingTo(BigDecimal.ZERO);
		});
	}

	@Test
	void givenLocalFormatCustomerPhone_thenTheSnapshotIsStoredInE164(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Setrika Satuan")
				.description(new Note("iron only"))
				.pricePerUnit(Money.of(5000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.IRON)
				.estimatedHours(24)
				.expressHours(12)
				.expressMultiplier(1.0d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, "0813 5550 1234", null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 3, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should()
				.save(orderCaptor.capture());

		thenSoftly(softly -> softly.then(orderCaptor.getValue().customerPhoneValue()).isEqualTo(CUSTOMER_PHONE));
	}

	@Test
	void givenClothingItems_thenSavesEachItemAgainstTheCreatedOrder(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Dry Clean Jas")
				.description(new Note("dry clean"))
				.pricePerUnit(Money.of(35000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.DRY_CLEAN)
				.estimatedHours(72)
				.expressHours(36)
				.expressMultiplier(2.0d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest("01CUSTOMERINTAN00000000000", CUSTOMER_NAME,
				CUSTOMER_PHONE, null, null, SERVICE_ID,
				List.of(new OrderCreateRequest.Item(ClothingType.JACKET, "Jas Hitam", 2),
						new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja Putih", 3)),
				5, null, null, null, null, null, null, null, null, null, null);
		willReturn(true).given(customerGateway)
				.belongsToTenant(any(CustomerVerificationHttpRequest.class));
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should(times(2))
				.save(itemCaptor.capture());
		then(presenter).should()
				.present(responseCaptor.capture());

		List<OrderItem> items = itemCaptor.getAllValues();
		OrderCreateResponse response = responseCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(items.getFirst().type()).isEqualTo(ClothingType.JACKET);
			softly.then(items.getFirst().orderId()).isEqualTo(ORDER_ID);
			softly.then(items.getLast().type()).isEqualTo(ClothingType.SHIRT);
			softly.then(items.getLast().quantity()).isEqualTo(3);
			softly.then(response.items()).hasSize(2);
			softly.then(response.order().subtotal().value()).isEqualByComparingTo(new BigDecimal("175000.00"));
			softly.then(response.order().customerId()).isEqualTo("01CUSTOMERINTAN00000000000");
		});
	}

	@Test
	void givenTwoStackedPromoCodes_thenBothAreRedeemedInASingleBatchCall(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Sepatu")
				.description(new Note("shoe wash"))
				.pricePerUnit(Money.of(50000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(36)
				.expressHours(18)
				.expressMultiplier(1.75d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, List.of("AAA", "BBB"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(
				new PromotionRedemptionHttpResponse(true, "Promotion applied", "01PROMOAAA0000000000000000", "AAA",
						new BigDecimal("10000")),
				new PromotionRedemptionHttpResponse(true, "Promotion applied", "01PROMOBBB0000000000000000", "BBB",
						new BigDecimal("8000"))))
				.given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));
		willAnswer(invocation -> invocation.<OrderPromotion>getArgument(0)).given(gateway)
				.save(any(OrderPromotion.class));

		useCase.execute(request, principal, presenter);

		then(promotionGateway).should()
				.redeem(redemptionCaptor.capture());
		then(presenter).should()
				.present(responseCaptor.capture());

		PromotionRedemptionHttpRequest redemption = redemptionCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(redemption.codes()).containsExactlyInAnyOrder("AAA", "BBB");
			softly.then(responseCaptor.getValue().promotions()).hasSize(2);
			softly.then(responseCaptor.getValue().order().discount().value())
					.isEqualByComparingTo(new BigDecimal("18000.00"));
			softly.then(responseCaptor.getValue().order().totalPrice().value())
					.isEqualByComparingTo(new BigDecimal("82000.00"));
		});
	}

	@Test
	void givenDuplicatePromoCodesAfterTrimming_thenThrowsInvalidOrderStateException(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Sepatu")
				.description(new Note("shoe wash"))
				.pricePerUnit(Money.of(50000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(36)
				.expressHours(18)
				.expressMultiplier(1.75d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, null, null, null, null, null, null, null,
				List.of("HEMAT10", " HEMAT10 "), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderStateException.class)
				.hasMessage("Duplicate promo code: HEMAT10"));

		then(promotionGateway).shouldHaveNoInteractions();
		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenSaveFailsAfterPromoRedemption_thenReleasesTheRedemptionAndRethrows(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 2.0d, null, null, null, null, null, null, List.of("HEMAT10"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID, "HEMAT10",
				new BigDecimal("2000")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willThrow(new IllegalStateException("connection reset")).given(gateway)
				.save(any(Order.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("connection reset"));

		then(promotionGateway).should()
				.redeem(redemptionCaptor.capture());
		then(promotionGateway).should()
				.release(releaseCaptor.capture());
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));

		then(promotionGateway).should()
				.markSagaReleased(sagaCaptor.capture());
		then(promotionGateway).should(never())
				.markSagaCommittedAfterCommit(any(OrderPromotionSaga.class));

		PromotionReleaseHttpRequest release = releaseCaptor.getValue();
		OrderPromotionSaga released = sagaCaptor.getValue();

		thenSoftly(softly -> {
			softly.then(release.tenantId()).isEqualTo(TENANT_ID);
			softly.then(release.referenceId()).isEqualTo(redemptionCaptor.getValue().referenceId());
			softly.then(release.releasedBy()).isEqualTo(STAFF_ID);
			softly.then(released.status()).isEqualTo(OrderPromotionSagaStatus.RELEASED);
			softly.then(released.referenceId()).isEqualTo(release.referenceId());
		});
	}

	@Test
	void givenOutboxWriteFailsAfterPromoRedemption_thenReleasesTheRedemptionLikeAnyPersistFailure(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.SUPER_STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Karpet")
				.description(new Note("carpet wash"))
				.pricePerUnit(Money.of(15000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.SPECIALTY)
				.estimatedHours(72)
				.expressHours(36)
				.expressMultiplier(1.5d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 4.0d, null, null, null, null, null, null, List.of("KARPETBERSIH"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID,
				"KARPETBERSIH", new BigDecimal("6000")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));
		willAnswer(invocation -> invocation.<OrderPromotion>getArgument(0)).given(gateway)
				.save(any(OrderPromotion.class));
		willThrow(new IllegalStateException("analytics_events insert failed")).given(publisher)
				.save(any(OrderAnalyticsEvent.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("analytics_events insert failed"));

		then(promotionGateway).should()
				.release(releaseCaptor.capture());
		then(promotionGateway).should()
				.markSagaReleased(sagaCaptor.capture());
		then(promotionGateway).should(never())
				.markSagaCommittedAfterCommit(any(OrderPromotionSaga.class));
		then(publisher).should(never())
				.publish(any(com.ferry.order.domain.analytics.OrderAnalyticsEvent.class));
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));

		thenSoftly(softly -> {
			softly.then(releaseCaptor.getValue().tenantId()).isEqualTo(TENANT_ID);
			softly.then(releaseCaptor.getValue().releasedBy()).isEqualTo(STAFF_ID);
			softly.then(sagaCaptor.getValue().status()).isEqualTo(OrderPromotionSagaStatus.RELEASED);
		});
	}
	@Test
	void givenPickupFailsAfterPromoRedemption_thenReleasesTheRedemptionAndRethrows(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Sepatu")
				.description(new Note("shoe wash"))
				.pricePerUnit(Money.of(50000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(36)
				.expressHours(18)
				.expressMultiplier(1.75d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, null, null, null, null, null, null, null, List.of("AAA", "BBB"), true, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(
				new PromotionRedemptionHttpResponse(true, "Promotion applied", "01PROMOAAA0000000000000000", "AAA",
						new BigDecimal("10000")),
				new PromotionRedemptionHttpResponse(true, "Promotion applied", "01PROMOBBB0000000000000000", "BBB",
						new BigDecimal("8000"))))
				.given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderPromotion>getArgument(0)).given(gateway)
				.save(any(OrderPromotion.class));
		willThrow(new IllegalStateException("status transition failed")).given(gateway)
				.markPickedUp(any(Order.class), any(OrderAuthPrincipal.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("status transition failed"));

		then(promotionGateway).should()
				.release(releaseCaptor.capture());
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));

		thenSoftly(softly -> softly.then(releaseCaptor.getValue().referenceId()).startsWith("INV-"));
	}

	@Test
	void givenReleaseAlsoFails_thenTheOriginalFailureStillSurfacesWithTheReleaseFailureSuppressed(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Setrika Satuan")
				.description(new Note("iron only"))
				.pricePerUnit(Money.of(5000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.IRON)
				.estimatedHours(24)
				.expressHours(12)
				.expressMultiplier(1.0d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, List.of("HEMAT10"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID, "HEMAT10",
				new BigDecimal("1500")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willThrow(new IllegalStateException("insert failed")).given(gateway)
				.save(any(Order.class));
		willThrow(new IllegalStateException("promotion service down")).given(promotionGateway)
				.release(any(PromotionReleaseHttpRequest.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("insert failed")
				.hasSuppressedException(new IllegalStateException("promotion service down")));

		then(promotionGateway).should()
				.release(any(PromotionReleaseHttpRequest.class));
		then(promotionGateway).should(never())
				.markSagaReleased(any(OrderPromotionSaga.class));
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));
	}

	@Test
	void givenSaveFailsWithoutAnyPromoCode_thenNothingIsReleased(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Setrika Satuan")
				.description(new Note("iron only"))
				.pricePerUnit(Money.of(5000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.IRON)
				.estimatedHours(24)
				.expressHours(12)
				.expressMultiplier(1.0d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willThrow(new IllegalStateException("insert failed")).given(gateway)
				.save(any(Order.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("insert failed"));

		then(promotionGateway).shouldHaveNoInteractions();
		then(promotionGateway).shouldHaveNoInteractions();
	}

	@Test
	void givenPromoCode_thenOpensTheSagaBeforeRedeemingAndMarksItCommittedAfterPersisting(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Kiloan Reguler")
				.description(new Note("regular wash"))
				.pricePerUnit(Money.of(7000L))
				.unit(ServiceUnit.KG)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.expressHours(24)
				.expressMultiplier(1.5d)
				.popular(true)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, 3.0d, null, null, null, null, null, null, List.of("GAJIAN25"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID, "GAJIAN25",
				new BigDecimal("2500")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));
		willAnswer(invocation -> invocation.<OrderPromotion>getArgument(0)).given(gateway)
				.save(any(OrderPromotion.class));

		useCase.execute(request, principal, presenter);

		InOrder inOrder = Mockito.inOrder(promotionGateway, promotionGateway, gateway, presenter);
		then(promotionGateway).should(inOrder)
				.openSaga(sagaCaptor.capture());
		then(promotionGateway).should(inOrder)
				.redeem(redemptionCaptor.capture());
		then(gateway).should(inOrder)
				.save(any(Order.class));
		then(promotionGateway).should(inOrder)
				.markSagaCommittedAfterCommit(sagaCaptor.capture());
		then(presenter).should(inOrder)
				.present(any(OrderCreateResponse.class));
		then(promotionGateway).should(never())
				.markSagaReleased(any(OrderPromotionSaga.class));
		then(promotionGateway).should(never())
				.release(any(PromotionReleaseHttpRequest.class));

		OrderPromotionSaga opened = sagaCaptor.getAllValues().getFirst();
		OrderPromotionSaga committed = sagaCaptor.getAllValues().getLast();

		thenSoftly(softly -> {
			softly.then(opened.status()).isEqualTo(OrderPromotionSagaStatus.PENDING);
			softly.then(opened.tenantId()).isEqualTo(TENANT_ID);
			softly.then(opened.referenceId()).isEqualTo(redemptionCaptor.getValue().referenceId());
			softly.then(opened.createdBy()).isEqualTo(STAFF_ID);
			softly.then(opened.attempts()).isZero();
			softly.then(committed.status()).isEqualTo(OrderPromotionSagaStatus.COMMITTED);
			softly.then(committed.referenceId()).isEqualTo(opened.referenceId());
		});
	}

	@Test
	void givenRedemptionFailsInTransit_thenTheSagaStaysPendingForTheSweeperAndNothingIsReleased(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Setrika Satuan")
				.description(new Note("iron only"))
				.pricePerUnit(Money.of(5000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.IRON)
				.estimatedHours(24)
				.expressHours(12)
				.expressMultiplier(1.0d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 4, null, null, null, null, null, null, null, List.of("MERDEKA17"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willThrow(new PromotionUnavailableException("Promotion service is unavailable. Please try again.",
				new RuntimeException("read timed out"))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(PromotionUnavailableException.class)
				.hasMessage("Promotion service is unavailable. Please try again."));

		then(promotionGateway).should()
				.openSaga(sagaCaptor.capture());
		then(promotionGateway).should(never())
				.markSagaReleased(any(OrderPromotionSaga.class));
		then(promotionGateway).should(never())
				.markSagaCommittedAfterCommit(any(OrderPromotionSaga.class));
		then(promotionGateway).should(never())
				.release(any(PromotionReleaseHttpRequest.class));
		then(gateway).should(never())
				.save(any(Order.class));

		thenSoftly(softly -> softly.then(sagaCaptor.getValue().status()).isEqualTo(OrderPromotionSagaStatus.PENDING));
	}

	@Test
	void givenReleaseSucceedsButClosingTheSagaFails_thenTheOriginalFailureSurfacesWithTheSagaFailureSuppressed(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Karpet")
				.description(new Note("carpet deep clean"))
				.pricePerUnit(Money.of(30000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.SPECIALTY)
				.estimatedHours(96)
				.expressHours(48)
				.expressMultiplier(1.25d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 1, null, null, null, null, null, null, null, List.of("RAMADHAN"), null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(List.of(new PromotionRedemptionHttpResponse(true, "Promotion applied", PROMOTION_ID, "RAMADHAN",
				new BigDecimal("3000")))).given(promotionGateway)
				.redeem(any(PromotionRedemptionHttpRequest.class));
		willThrow(new IllegalStateException("orders insert failed")).given(gateway)
				.save(any(Order.class));
		willThrow(new IllegalStateException("saga row locked")).given(promotionGateway)
				.markSagaReleased(any(OrderPromotionSaga.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("orders insert failed")
				.hasSuppressedException(new IllegalStateException("saga row locked")));

		then(promotionGateway).should()
				.release(any(PromotionReleaseHttpRequest.class));
		then(presenter).should(never())
				.present(any(OrderCreateResponse.class));
	}

	@Test
	void givenPickedUpImmediatelyFlag_thenGatewayMarksTheOrderPickedUpBeforePresenting(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Sepatu")
				.description(new Note("shoe wash"))
				.pricePerUnit(Money.of(25000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(36)
				.expressHours(18)
				.expressMultiplier(1.75d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, null, true, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder()
						.status(OrderStatus.PICKED_UP)
						.build())
				.given(gateway)
				.markPickedUp(any(Order.class), any(OrderAuthPrincipal.class));
		willReturn(com.ferry.order.domain.analytics.OrderAnalyticsEvent.create(OrderAnalyticsAggregate.ORDER, OrderAnalyticsEventType.ORDER_CREATED,
				TENANT_ID, ORDER_ID, 0, "{}", STAFF_ID)).given(publisher)
				.save(any(OrderAnalyticsEvent.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should()
				.markPickedUp(orderCaptor.capture(), eq(principal));
		then(publisher).should()
				.save(analyticsCaptor.capture());
		then(publisher).should()
				.publish(any(com.ferry.order.domain.analytics.OrderAnalyticsEvent.class));
		then(presenter).should()
				.present(responseCaptor.capture());

		thenSoftly(softly -> {
			softly.then(orderCaptor.getValue().id()).isEqualTo(ORDER_ID);
			softly.then(orderCaptor.getValue().status()).isEqualTo(OrderStatus.PENDING);
			softly.then(responseCaptor.getValue().order().status()).isEqualTo(OrderStatus.PICKED_UP);
			softly.then(analyticsCaptor.getValue().type()).isEqualTo(OrderAnalyticsEventType.ORDER_CREATED);
			softly.then(analyticsCaptor.getValue().aggregateId()).isEqualTo(ORDER_ID);
			softly.then(((OrderAnalyticsMessage) analyticsCaptor.getValue().payload()).status())
					.isEqualTo(OrderStatus.PICKED_UP);
		});
	}

	@Test
	void givenNoPickedUpImmediatelyFlag_thenGatewayNeverMarksTheOrderPickedUp(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Sepatu")
				.description(new Note("shoe wash"))
				.pricePerUnit(Money.of(25000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(36)
				.expressHours(18)
				.expressMultiplier(1.75d)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null, null, null, null, null, null, null, null);
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should(never())
				.markPickedUp(any(Order.class), any(OrderAuthPrincipal.class));
	}

	@Test
	void givenFourPhotos_thenThrowsInvalidOrderAttachmentException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null,
				null, null, null, null, null, null,
				List.of(PHOTO_KEY_FRONT, PHOTO_KEY_BACK, PHOTO_KEY_LABEL, PHOTO_KEY_STAIN));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("An order can have at most 3 photos"));

		then(gateway).shouldHaveNoInteractions();
		then(attachmentStorage).shouldHaveNoInteractions();
	}

	@Test
	void givenPhotoKeyOfAnotherTenant_thenThrowsInvalidOrderAttachmentException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null,
				null, null, null, null, null, null,
				List.of("order/attachment/01TENANTKAMBOJA00000000000/01JPHOTOKAMBOJA0000000000.webp"));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("Photo object key does not belong to this tenant"));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenPhotoAlreadyAttachedToAnOrder_thenThrowsInvalidOrderAttachmentException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null,
				null, null, null, null, null, null, List.of(PHOTO_KEY_FRONT));
		willReturn(true).given(gateway)
				.isAttached(any(OrderAttachmentKey.class));

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("This photo is already attached to an order"));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenPhotoThatWasNeverUploaded_thenThrowsNotFoundException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null,
				null, null, null, null, null, null, List.of(PHOTO_KEY_FRONT));
		willReturn(Optional.empty()).given(attachmentStorage)
				.find(anyString());

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Photo upload not found"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenUploadedPhotoThatIsNotWebp_thenThrowsInvalidOrderAttachmentException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.SHIRT, "Kemeja", 1)), 2, null, null, null,
				null, null, null, null, null, null, List.of(PHOTO_KEY_FRONT));
		willReturn(Optional.of(new OrderAttachmentObject("image/png", 52_000L, "4_zmelati_front_v1")))
				.given(attachmentStorage)
				.find(anyString());

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("Photo must be a WebP image"));

		then(gateway).should(never())
				.save(any(Order.class));
	}

	@Test
	void givenTwoUploadedPhotos_thenAttachesBothAsDropOffPhotosOfTheCreatedOrder(){
		Instant now = Instant.now();
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		LaundryService service = LaundryService.builder()
				.id(SERVICE_ID)
				.tenantId(TENANT_ID)
				.name("Cuci Karpet")
				.description(new Note("carpet wash"))
				.pricePerUnit(Money.of(30000L))
				.unit(ServiceUnit.ITEM)
				.category(ServiceCategory.WASH)
				.estimatedHours(48)
				.popular(false)
				.active(true)
				.deleted(false)
				.createdAt(now)
				.createdBy(STAFF_ID)
				.updatedAt(now)
				.updatedBy(STAFF_ID)
				.build();
		OrderCreateRequest request = new OrderCreateRequest(null, CUSTOMER_NAME, CUSTOMER_PHONE, null, null,
				SERVICE_ID, List.of(new OrderCreateRequest.Item(ClothingType.OTHER, "Karpet", 1)), 1, null, null, null,
				null, null, null, null, null, null, List.of(PHOTO_KEY_FRONT, " ", PHOTO_KEY_BACK));
		willReturn(Optional.of(service)).given(gateway)
				.findServiceById(any(LaundryServiceId.class), any(TenantId.class));
		willReturn(Optional.of(new OrderAttachmentObject("image/webp", 184_320L, "4_zmelati_front_v1")))
				.given(attachmentStorage)
				.find(PHOTO_KEY_FRONT);
		willReturn(Optional.of(new OrderAttachmentObject("image/webp", 96_512L, "4_zmelati_back_v1")))
				.given(attachmentStorage)
				.find(PHOTO_KEY_BACK);
		willAnswer(invocation -> invocation.<Order>getArgument(0).toBuilder().id(ORDER_ID).build())
				.given(gateway)
				.save(any(Order.class));
		willAnswer(invocation -> invocation.<OrderItem>getArgument(0)).given(gateway)
				.save(any(OrderItem.class));

		useCase.execute(request, principal, presenter);

		then(gateway).should(times(2))
				.save(attachmentCaptor.capture());
		then(presenter).should()
				.present(any(OrderCreateResponse.class));

		List<OrderAttachment> attachments = attachmentCaptor.getAllValues();

		thenSoftly(softly -> {
			softly.then(attachments).extracting(OrderAttachment::objectKey)
					.containsExactly(PHOTO_KEY_FRONT, PHOTO_KEY_BACK);
			softly.then(attachments).extracting(OrderAttachment::versionId)
					.containsExactly("4_zmelati_front_v1", "4_zmelati_back_v1");
			softly.then(attachments).extracting(OrderAttachment::orderId)
					.containsOnly(ORDER_ID);
			softly.then(attachments).extracting(OrderAttachment::type)
					.containsOnly(OrderAttachmentType.DROP_OFF);
			softly.then(attachments).extracting(OrderAttachment::createdBy)
					.containsOnly(STAFF_ID);
		});
	}

}

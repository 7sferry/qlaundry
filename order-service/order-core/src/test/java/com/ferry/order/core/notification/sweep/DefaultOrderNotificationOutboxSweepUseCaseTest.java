package com.ferry.order.core.notification.sweep;

import com.ferry.order.core.notification.OrderNotificationOutboxConstant;
import com.ferry.order.domain.notification.OrderNotificationEvent;
import com.ferry.order.domain.notification.OrderNotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultOrderNotificationOutboxSweepUseCaseTest{

	private static final String TENANT_ID = "01TENANTMELATIWANGI00000";
	private static final String ANDI_ID = "01STAFFANDIPRATAMA000000";
	private static final String FIRST_EVENT_ID = "01NOTIFEVENTKEMEJA000000";
	private static final String SECOND_EVENT_ID = "01NOTIFEVENTSPREI0000000";
	private static final String FIRST_ORDER_ID = "01ORDERKEMEJAPUTIH000000";
	private static final String SECOND_ORDER_ID = "01ORDERSPREIBIRU00000000";
	private static final Duration GRACE_PERIOD = Duration.ofMinutes(2);
	private static final int SWEEP_BATCH_SIZE = 50;

	@Mock
	private OrderNotificationOutboxSweepGateway gateway;
	@Captor
	private ArgumentCaptor<Instant> cutoffCaptor;
	@Captor
	private ArgumentCaptor<OrderNotificationEvent> failureCaptor;

	private DefaultOrderNotificationOutboxSweepUseCase useCase;

	@BeforeEach
	void givenAGracePeriodAndBatchSize(){
		useCase = new DefaultOrderNotificationOutboxSweepUseCase(gateway, GRACE_PERIOD, SWEEP_BATCH_SIZE);
	}

	@Test
	void givenNoStaleEvents_whenSweeping_thenReturnsAnEmptyResponse(){
		willReturn(List.of()).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());

		OrderNotificationOutboxSweepResponse response = useCase.execute();

		then(gateway).should(never()).republish(any(OrderNotificationEvent.class));
		thenSoftly(softly -> {
			softly.then(response.isEmpty()).isTrue();
		});
	}

	@Test
	void givenTheGracePeriod_whenSweeping_thenLooksForEventsOlderThanItInOneBatch(){
		Instant before = Instant.now();
		willReturn(List.of()).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());

		useCase.execute();

		then(gateway).should().findUnpublishedCreatedBefore(cutoffCaptor.capture(), eq(SWEEP_BATCH_SIZE));
		thenSoftly(softly -> {
			softly.then(cutoffCaptor.getValue()).isBetween(before.minus(GRACE_PERIOD), Instant.now().minus(GRACE_PERIOD));
		});
	}

	@Test
	void givenStaleEvents_whenSweeping_thenRepublishesEach(){
		OrderNotificationEvent kemeja = OrderNotificationEvent.create(OrderNotificationType.ORDER_STAFF_ASSIGNED,
				TENANT_ID, FIRST_ORDER_ID, "{\"orderNumber\":\"INV-20261206-1AB2CD\"}", ANDI_ID).toBuilder()
				.id(FIRST_EVENT_ID).build();
		OrderNotificationEvent sprei = OrderNotificationEvent.create(OrderNotificationType.ORDER_STAFF_ASSIGNED,
				TENANT_ID, SECOND_ORDER_ID, "{\"orderNumber\":\"INV-20261206-3EF4GH\"}", ANDI_ID).toBuilder()
				.id(SECOND_EVENT_ID).build();
		willReturn(List.of(kemeja, sprei)).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());
		willDoNothing().given(gateway).republish(any(OrderNotificationEvent.class));

		OrderNotificationOutboxSweepResponse response = useCase.execute();

		then(gateway).should().republish(kemeja);
		then(gateway).should().republish(sprei);
		then(gateway).should(never()).recordFailure(any(OrderNotificationEvent.class));
		thenSoftly(softly -> {
			softly.then(response.republished()).isEqualTo(2);
			softly.then(response.failed()).isZero();
		});
	}

	@Test
	void givenOneRepublishFails_whenSweeping_thenRecordsItsFailureAndCarriesOn(){
		OrderNotificationEvent kemeja = OrderNotificationEvent.create(OrderNotificationType.ORDER_STAFF_ASSIGNED,
				TENANT_ID, FIRST_ORDER_ID, "{\"orderNumber\":\"INV-20261206-1AB2CD\"}", ANDI_ID).toBuilder()
				.id(FIRST_EVENT_ID).build();
		OrderNotificationEvent sprei = OrderNotificationEvent.create(OrderNotificationType.ORDER_STAFF_ASSIGNED,
				TENANT_ID, SECOND_ORDER_ID, "{\"orderNumber\":\"INV-20261206-3EF4GH\"}", ANDI_ID).toBuilder()
				.id(SECOND_EVENT_ID).build();
		willReturn(List.of(kemeja, sprei)).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());
		willThrow(new IllegalStateException("redis down")).given(gateway).republish(kemeja);
		willDoNothing().given(gateway).republish(sprei);

		OrderNotificationOutboxSweepResponse response = useCase.execute();

		then(gateway).should().recordFailure(failureCaptor.capture());
		thenSoftly(softly -> {
			softly.then(failureCaptor.getValue().id()).isEqualTo(FIRST_EVENT_ID);
			softly.then(failureCaptor.getValue().attempts()).isEqualTo(1);
			softly.then(failureCaptor.getValue().lastError()).isEqualTo("java.lang.IllegalStateException: redis down");
			softly.then(failureCaptor.getValue().updatedBy()).isEqualTo(OrderNotificationOutboxConstant.SWEEPER_ACTOR);
			softly.then(response.republished()).isEqualTo(1);
			softly.then(response.failed()).isEqualTo(1);
		});
	}

}

package com.ferry.order.core.email.sweep;

import com.ferry.order.core.email.OrderEmailOutboxConstant;
import com.ferry.order.domain.common.Email;
import com.ferry.order.domain.email.OrderEmailTrigger;
import com.ferry.order.domain.email.OrderEmailTriggerType;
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
class DefaultOrderEmailOutboxSweepUseCaseTest{

	private static final String TENANT_ID = "01TENANTCEMPAKABERSIH000";
	private static final String SITI_ID = "01STAFFSITIRAHAYU0000000";
	private static final String FIRST_TRIGGER_ID = "01EMAILTRIGGERJAKET00000";
	private static final String SECOND_TRIGGER_ID = "01EMAILTRIGGERSELIMUT000";
	private static final String FIRST_ORDER_ID = "01ORDERJAKETDENIM0000000";
	private static final String SECOND_ORDER_ID = "01ORDERSELIMUTTEBAL00000";
	private static final Duration GRACE_PERIOD = Duration.ofMinutes(3);
	private static final int SWEEP_BATCH_SIZE = 40;

	@Mock
	private OrderEmailOutboxSweepGateway gateway;
	@Captor
	private ArgumentCaptor<Instant> cutoffCaptor;
	@Captor
	private ArgumentCaptor<OrderEmailTrigger> failureCaptor;

	private DefaultOrderEmailOutboxSweepUseCase useCase;

	@BeforeEach
	void givenAGracePeriodAndBatchSize(){
		useCase = new DefaultOrderEmailOutboxSweepUseCase(gateway, GRACE_PERIOD, SWEEP_BATCH_SIZE);
	}

	@Test
	void givenNoStaleTriggers_whenSweeping_thenReturnsAnEmptyResponse(){
		willReturn(List.of()).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());

		OrderEmailOutboxSweepResponse response = useCase.execute();

		then(gateway).should(never()).republish(any(OrderEmailTrigger.class));
		thenSoftly(softly -> {
			softly.then(response.isEmpty()).isTrue();
		});
	}

	@Test
	void givenTheGracePeriod_whenSweeping_thenLooksForTriggersOlderThanItInOneBatch(){
		Instant before = Instant.now();
		willReturn(List.of()).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());

		useCase.execute();

		then(gateway).should().findUnpublishedCreatedBefore(cutoffCaptor.capture(), eq(SWEEP_BATCH_SIZE));
		thenSoftly(softly -> {
			softly.then(cutoffCaptor.getValue()).isBetween(before.minus(GRACE_PERIOD), Instant.now().minus(GRACE_PERIOD));
		});
	}

	@Test
	void givenStaleTriggers_whenSweeping_thenRepublishesEach(){
		OrderEmailTrigger jaket = OrderEmailTrigger.create(OrderEmailTriggerType.ORDER_COMPLETED, TENANT_ID,
				FIRST_ORDER_ID, new Email("rina@surelku.id"), "{\"orderNumber\":\"INV-20261210-5JK6LM\"}", SITI_ID)
				.toBuilder().id(FIRST_TRIGGER_ID).build();
		OrderEmailTrigger selimut = OrderEmailTrigger.create(OrderEmailTriggerType.ORDER_COMPLETED, TENANT_ID,
				SECOND_ORDER_ID, new Email("bayu@surelku.id"), "{\"orderNumber\":\"INV-20261210-7NP8QR\"}", SITI_ID)
				.toBuilder().id(SECOND_TRIGGER_ID).build();
		willReturn(List.of(jaket, selimut)).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());
		willDoNothing().given(gateway).republish(any(OrderEmailTrigger.class));

		OrderEmailOutboxSweepResponse response = useCase.execute();

		then(gateway).should().republish(jaket);
		then(gateway).should().republish(selimut);
		then(gateway).should(never()).recordFailure(any(OrderEmailTrigger.class));
		thenSoftly(softly -> {
			softly.then(response.republished()).isEqualTo(2);
			softly.then(response.failed()).isZero();
		});
	}

	@Test
	void givenOneRepublishFails_whenSweeping_thenRecordsItsFailureAndCarriesOn(){
		OrderEmailTrigger jaket = OrderEmailTrigger.create(OrderEmailTriggerType.ORDER_COMPLETED, TENANT_ID,
				FIRST_ORDER_ID, new Email("rina@surelku.id"), "{\"orderNumber\":\"INV-20261210-5JK6LM\"}", SITI_ID)
				.toBuilder().id(FIRST_TRIGGER_ID).build();
		OrderEmailTrigger selimut = OrderEmailTrigger.create(OrderEmailTriggerType.ORDER_COMPLETED, TENANT_ID,
				SECOND_ORDER_ID, new Email("bayu@surelku.id"), "{\"orderNumber\":\"INV-20261210-7NP8QR\"}", SITI_ID)
				.toBuilder().id(SECOND_TRIGGER_ID).build();
		willReturn(List.of(jaket, selimut)).given(gateway).findUnpublishedCreatedBefore(any(Instant.class), anyInt());
		willThrow(new IllegalStateException("stream unreachable")).given(gateway).republish(jaket);
		willDoNothing().given(gateway).republish(selimut);

		OrderEmailOutboxSweepResponse response = useCase.execute();

		then(gateway).should().recordFailure(failureCaptor.capture());
		thenSoftly(softly -> {
			softly.then(failureCaptor.getValue().id()).isEqualTo(FIRST_TRIGGER_ID);
			softly.then(failureCaptor.getValue().attempts()).isEqualTo(1);
			softly.then(failureCaptor.getValue().lastError()).isEqualTo("java.lang.IllegalStateException: stream unreachable");
			softly.then(failureCaptor.getValue().updatedBy()).isEqualTo(OrderEmailOutboxConstant.SWEEPER_ACTOR);
			softly.then(response.republished()).isEqualTo(1);
			softly.then(response.failed()).isEqualTo(1);
		});
	}

}

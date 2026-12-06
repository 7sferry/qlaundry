package com.ferry.order.gateway.notification.entity;

import com.ferry.order.domain.notification.OrderNotificationEvent;
import com.ferry.order.domain.notification.OrderNotificationEventStatus;
import com.ferry.order.domain.notification.OrderNotificationType;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@Setter
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "notification_events", indexes = @Index(name = "idx_notification_events_status_created_at", columnList = "status_id, created_at"))
public class OrderNotificationEventJpa{

	@Id
	@Column(nullable = false, length = 50)
	private String id;
	@Column(nullable = false)
	private short typeId;
	@Column(nullable = false, name = "tenant_id", length = 50)
	private String tenantId;
	@Column(nullable = false, name = "reference_id", length = 50)
	private String referenceId;
	@Column(nullable = false, columnDefinition = "text")
	private String payload;
	@Column(nullable = false)
	private short statusId;
	@Column(nullable = false)
	private Instant occurredAt;
	@Column(nullable = false)
	private int attempts;
	@Column(length = OrderNotificationEvent.LAST_ERROR_MAX_LENGTH)
	private String lastError;
	@Version
	private Integer version;
	@Column(nullable = false)
	private boolean deleted;
	@Column(nullable = false, length = 50, updatable = false)
	private String createdBy;
	@Column(nullable = false, name = "created_at", updatable = false)
	private Instant createdAt;
	@Column(nullable = false, length = 50)
	private String updatedBy;
	@Column(nullable = false)
	private Instant updatedAt;

	public static OrderNotificationEventJpa construct(String id, OrderNotificationEvent event){
		OrderNotificationEventJpa entity = new OrderNotificationEventJpa();
		entity.setId(id);
		entity.setTypeId(event.type().getValue());
		entity.setTenantId(event.tenantId());
		entity.setReferenceId(event.referenceId());
		entity.setPayload(event.payload());
		entity.setStatusId(event.status().getValue());
		entity.setOccurredAt(event.occurredAt());
		entity.setAttempts(event.attempts());
		entity.setLastError(event.lastError());
		entity.setCreatedBy(event.createdBy());
		entity.setCreatedAt(event.createdAt());
		entity.setUpdatedBy(event.updatedBy());
		entity.setUpdatedAt(event.updatedAt());
		entity.setDeleted(event.deleted());
		entity.setVersion(event.version());
		return entity;
	}

	public static OrderNotificationEvent construct(OrderNotificationEventJpa saved){
		return new OrderNotificationEvent(saved.getId(),
				OrderNotificationType.fromValue(saved.getTypeId()).orElseThrow(), saved.getTenantId(),
				saved.getReferenceId(), saved.getPayload(),
				OrderNotificationEventStatus.fromValue(saved.getStatusId()).orElseThrow(), saved.getOccurredAt(),
				saved.getAttempts(), saved.getLastError(), saved.getVersion(), saved.isDeleted(), saved.getCreatedAt(),
				saved.getCreatedBy(), saved.getUpdatedAt(), saved.getUpdatedBy());
	}

}

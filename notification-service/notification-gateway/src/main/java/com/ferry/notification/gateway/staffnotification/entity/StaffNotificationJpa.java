package com.ferry.notification.gateway.staffnotification.entity;

import com.ferry.notification.domain.staffnotification.StaffNotification;
import com.ferry.notification.domain.staffnotification.StaffNotificationType;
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
@Table(name = "staff_notifications",
		uniqueConstraints = @UniqueConstraint(name = "uk_staff_notifications_event_staff",
				columnNames = {"event_id", "staff_id"}),
		indexes = @Index(name = "idx_staff_notifications_tenant_staff_id", columnList = "tenant_id, staff_id, id"))
public class StaffNotificationJpa{

	@Id
	@Column(nullable = false, length = 50)
	private String id;
	@Column(nullable = false, name = "event_id", length = 50, updatable = false)
	private String eventId;
	@Column(nullable = false, name = "tenant_id", length = 50, updatable = false)
	private String tenantId;
	@Column(nullable = false, name = "staff_id", length = 50, updatable = false)
	private String staffId;
	@Column(nullable = false)
	private short typeId;
	@Column(nullable = false, length = 50)
	private String referenceId;
	@Column(nullable = false, length = 50)
	private String referenceNumber;
	@Column(nullable = false, length = 50)
	private String actorId;
	@Column(length = StaffNotification.ACTOR_NAME_MAX_LENGTH)
	private String actorName;
	private Instant readAt;
	@Version
	private Integer version;
	@Column(nullable = false)
	private boolean deleted;
	@Column(nullable = false, length = 50, updatable = false)
	private String createdBy;
	@Column(nullable = false, updatable = false)
	private Instant createdAt;
	@Column(nullable = false, length = 50)
	private String updatedBy;
	@Column(nullable = false)
	private Instant updatedAt;

	public static StaffNotificationJpa construct(String id, StaffNotification notification){
		StaffNotificationJpa entity = new StaffNotificationJpa();
		entity.setId(id);
		entity.setEventId(notification.eventId());
		entity.setTenantId(notification.tenantId());
		entity.setStaffId(notification.staffId());
		entity.setTypeId(notification.typeIdValue());
		entity.setReferenceId(notification.referenceId());
		entity.setReferenceNumber(notification.referenceNumber());
		entity.setActorId(notification.actorId());
		entity.setActorName(notification.actorName());
		entity.setReadAt(notification.readAt());
		entity.setVersion(notification.version());
		entity.setDeleted(false);
		entity.setCreatedBy(notification.actorId());
		entity.setCreatedAt(notification.createdAt());
		entity.setUpdatedBy(notification.read() ? notification.staffId() : notification.actorId());
		entity.setUpdatedAt(notification.updatedAt());
		return entity;
	}

	public static StaffNotification construct(StaffNotificationJpa saved){
		return new StaffNotification(saved.getId(), saved.getEventId(), saved.getTenantId(), saved.getStaffId(),
				StaffNotificationType.fromValue(saved.getTypeId()).orElseThrow(), saved.getReferenceId(),
				saved.getReferenceNumber(), saved.getActorId(), saved.getActorName(), saved.getReadAt(),
				saved.getVersion(), saved.getCreatedAt(), saved.getUpdatedAt());
	}

}

package com.ferry.order.gateway.order.entity;

import com.ferry.order.domain.attachment.OrderAttachment;
import com.ferry.order.domain.attachment.OrderAttachmentType;
import jakarta.persistence.*;
import lombok.AccessLevel;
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
@Table(name = "order_attachments",
		uniqueConstraints = @UniqueConstraint(name = "uq_order_attachments_object_key", columnNames = "object_key"))
public class OrderAttachmentJpa{

	@Id
	@Column(nullable = false, length = 50)
	private String id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@Getter(AccessLevel.PRIVATE)
	private OrderJpa order;
	@Setter(AccessLevel.PRIVATE)
	@Column(nullable = false, name = "order_id", insertable = false, updatable = false)
	private String orderId;
	@Column(nullable = false)
	private short typeId;
	@Column(nullable = false, length = 200)
	private String objectKey;
	@Column(length = 200)
	private String versionId;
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

	public void setOrder(OrderJpa order){
		this.order = order;
		this.orderId = order.getId();
	}

	public static OrderAttachmentJpa construct(String id, OrderAttachment attachment, OrderJpa order){
		OrderAttachmentJpa entity = new OrderAttachmentJpa();
		entity.setId(id);
		entity.setOrder(order);
		entity.setTypeId(attachment.type().getValue());
		entity.setObjectKey(attachment.objectKey());
		entity.setVersionId(attachment.versionId());
		entity.setCreatedBy(attachment.createdBy());
		entity.setCreatedAt(attachment.createdAt());
		entity.setUpdatedBy(attachment.updatedBy());
		entity.setUpdatedAt(attachment.updatedAt());
		entity.setDeleted(attachment.deleted());
		entity.setVersion(attachment.version());
		return entity;
	}

	public static OrderAttachment construct(OrderAttachmentJpa saved){
		return new OrderAttachment(saved.getId(), saved.getOrderId(),
				OrderAttachmentType.fromValue(saved.getTypeId()).orElseThrow(), saved.getObjectKey(),
				saved.getVersionId(), saved.getVersion(), saved.isDeleted(), saved.getCreatedAt(), saved.getCreatedBy(),
				saved.getUpdatedAt(), saved.getUpdatedBy());
	}

}

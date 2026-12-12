package com.ferry.order.gateway.email.entity;

import com.ferry.order.domain.common.Email;
import com.ferry.order.domain.email.OrderEmailTrigger;
import com.ferry.order.domain.email.OrderEmailTriggerStatus;
import com.ferry.order.domain.email.OrderEmailTriggerType;
import com.ferry.utils.crypto.CryptoAad;
import com.ferry.utils.crypto.CryptoTool;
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
@Table(name = OrderEmailTriggerJpa.TABLE, indexes = @Index(name = "idx_email_triggers_status_created_at", columnList = "status_id, created_at"))
public class OrderEmailTriggerJpa{
	static final String TABLE = "email_triggers";
	private static final String COLUMN_RECIPIENT = "recipient";
	private static final String COLUMN_PAYLOAD = "payload";

	@Id
	@Column(nullable = false, length = 50)
	private String id;
	@Column(nullable = false)
	private short typeId;
	@Column(nullable = false, name = "tenant_id", length = 50)
	private String tenantId;
	@Column(nullable = false, name = "reference_id", length = 50)
	private String referenceId;
	@Column(name = "recipient", nullable = false, length = 512)
	private String recipientCipher;
	@Column(name = "payload", nullable = false, columnDefinition = "text")
	private String payloadCipher;
	@Column(nullable = false)
	private short statusId;
	@Column(nullable = false)
	private int attempts;
	@Column(length = OrderEmailTrigger.LAST_ERROR_MAX_LENGTH)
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

	private static CryptoAad recipientAad(String id){
		return new CryptoAad(TABLE, COLUMN_RECIPIENT, id);
	}

	private static CryptoAad payloadAad(String id){
		return new CryptoAad(TABLE, COLUMN_PAYLOAD, id);
	}

	public static OrderEmailTriggerJpa construct(String id, OrderEmailTrigger trigger, CryptoTool cryptoTool){
		OrderEmailTriggerJpa entity = new OrderEmailTriggerJpa();
		entity.setId(id);
		entity.setTypeId(trigger.type().getValue());
		entity.setTenantId(trigger.tenantId());
		entity.setReferenceId(trigger.referenceId());
		entity.setRecipientCipher(cryptoTool.encrypt(trigger.recipientValue(), recipientAad(id)));
		entity.setPayloadCipher(cryptoTool.encrypt(trigger.payload(), payloadAad(id)));
		entity.setStatusId(trigger.status().getValue());
		entity.setAttempts(trigger.attempts());
		entity.setLastError(trigger.lastError());
		entity.setCreatedBy(trigger.createdBy());
		entity.setCreatedAt(trigger.createdAt());
		entity.setUpdatedBy(trigger.updatedBy());
		entity.setUpdatedAt(trigger.updatedAt());
		entity.setDeleted(trigger.deleted());
		entity.setVersion(trigger.version());
		return entity;
	}

	public static OrderEmailTrigger construct(OrderEmailTriggerJpa saved, CryptoTool cryptoTool){
		String recipient = cryptoTool.decrypt(saved.getRecipientCipher(), recipientAad(saved.getId()));
		String payload = cryptoTool.decrypt(saved.getPayloadCipher(), payloadAad(saved.getId()));
		return new OrderEmailTrigger(saved.getId(), OrderEmailTriggerType.fromValue(saved.getTypeId()).orElseThrow(),
				saved.getTenantId(), saved.getReferenceId(), new Email(recipient), payload,
				OrderEmailTriggerStatus.fromValue(saved.getStatusId()).orElseThrow(), saved.getAttempts(),
				saved.getLastError(), saved.getVersion(), saved.isDeleted(), saved.getCreatedAt(), saved.getCreatedBy(),
				saved.getUpdatedAt(), saved.getUpdatedBy());
	}

}

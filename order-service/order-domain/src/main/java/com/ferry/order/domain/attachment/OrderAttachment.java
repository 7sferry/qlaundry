package com.ferry.order.domain.attachment;

import com.ferry.order.domain.common.exception.InvalidOrderStateException;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderAttachment(
	String id,
	String orderId,
	OrderAttachmentType type,
	String objectKey,
	String versionId,
	Integer version,
	boolean deleted,
	Instant createdAt,
	String createdBy,
	Instant updatedAt,
	String updatedBy){

	public OrderAttachment{
		if(orderId == null || orderId.isBlank()){
			throw new InvalidOrderStateException("Order id must not be blank");
		}
		if(type == null){
			throw new InvalidOrderStateException("Attachment type must not be null");
		}
		if(objectKey == null || objectKey.isBlank()){
			throw new InvalidOrderStateException("Attachment object key must not be blank");
		}
	}

	public static OrderAttachment attach(String orderId, OrderAttachmentType type, OrderAttachmentKey objectKey,
	                                     String versionId, String createdBy){
		Instant now = Instant.now();
		return new OrderAttachment(null, orderId, type, objectKey.value(), versionId, null, false, now, createdBy, now,
				createdBy);
	}

}

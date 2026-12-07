package com.ferry.order.webservice.order.detail;

import java.math.BigDecimal;
import java.util.List;

/************************
 * Made by [MR Ferry™]  *
 * on Agustus 2026      *
 ************************/

public record OrderDetailRestResponse(
	String id,
	String orderNumber,
	String customerId,
	String customerName,
	String customerPhone,
	String customerEmail,
	String customerAddress,
	String serviceId,
	String serviceName,
	String unit,
	BigDecimal unitPrice,
	int quantity,
	Double weightKg,
	BigDecimal subtotal,
	BigDecimal discount,
	List<Promotion> promotions,
	BigDecimal totalPrice,
	String priority,
	String paymentMethod,
	String paymentStatus,
	String status,
	String notes,
	String staffNotes,
	long pickupAt,
	long estimatedDeliveryAt,
	Long completedAt,
	long createdAt,
	List<Item> items,
	List<Machine> machines,
	List<Staff> staffs,
	List<Attachment> attachments){

	public record Item(
		String type,
		String label,
		int quantity){

	}

	public record Promotion(
		String promotionId,
		String code,
		BigDecimal discountAmount){

	}

	public record Machine(
		String machineId,
		String name,
		String type){

	}

	public record Staff(
		String staffId){

	}

	public record Attachment(
		String attachmentId,
		String type,
		String url,
		long createdAt){

	}

}
